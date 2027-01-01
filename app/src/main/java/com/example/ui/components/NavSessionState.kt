package com.example.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.concurrent.ConcurrentHashMap

/**
 * Pure in-memory navigation back-stack state store.
 *
 * Strictly temporary (RAM only):
 * - NO SharedPreferences, DataStore, database, or Bundle/savedInstanceState persistence.
 * - Restores exact scroll position, selected tab, filters, expanded sections, and other
 *   transient UI state when pressing Back to a screen still on the navigation back stack.
 * - Automatically clears state as soon as a screen is popped from the back stack, and
 *   starts completely empty after an app restart.
 */
object NavSessionState {
    data class ListScrollPos(val index: Int = 0, val offset: Int = 0)

    private object NullSentinel

    private val entries = ConcurrentHashMap<String, Any>()
    private val revealedByScope = ConcurrentHashMap<String, MutableSet<Any>>()
    private val retiredScopes = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var trackingActiveScopes = false

    @Volatile
    private var activeScopes: Set<String> = emptySet()

    fun retainOnlyScopes(liveScopeIds: Set<String>) {
        trackingActiveScopes = true
        val previous = activeScopes
        activeScopes = liveScopeIds
        liveScopeIds.forEach { retiredScopes.remove(it) }
        previous.forEach { prevId ->
            if (prevId !in liveScopeIds) {
                retiredScopes.add(prevId)
            }
        }
        val prefixToKeep = liveScopeIds.mapTo(HashSet(liveScopeIds.size)) { "$it::" }
        val iterator = entries.keys.iterator()
        while (iterator.hasNext()) {
            val fullKey = iterator.next()
            val scopePrefix = fullKey.substringBefore("::", missingDelimiterValue = "") + "::"
            val scopeId = scopePrefix.removeSuffix("::")
            if (scopePrefix !in prefixToKeep) {
                if (scopeId.isNotEmpty()) retiredScopes.add(scopeId)
                iterator.remove()
            }
        }
        val revIterator = revealedByScope.keys.iterator()
        while (revIterator.hasNext()) {
            val scopeId = revIterator.next()
            if (scopeId !in liveScopeIds) {
                retiredScopes.add(scopeId)
                revIterator.remove()
            }
        }
        while (retiredScopes.size > 128) {
            val first = retiredScopes.firstOrNull() ?: break
            retiredScopes.remove(first)
        }
    }

    fun tryMarkRevealed(scope: String, key: Any): Boolean {
        if (trackingActiveScopes && scope in retiredScopes && scope !in activeScopes) return false
        val set = revealedByScope.getOrPut(scope) { ConcurrentHashMap.newKeySet() }
        return set.add(key)
    }

    fun isScopeActive(scope: String): Boolean {
        return !trackingActiveScopes || scope in activeScopes || scope !in retiredScopes
    }

    private fun fullKey(scope: String, key: String): String = "$scope::$key"

    fun hasKey(scope: String, key: String): Boolean = entries.containsKey(fullKey(scope, key))

    @Suppress("UNCHECKED_CAST")
    fun <T> get(scope: String, key: String): T? {
        val raw = entries[fullKey(scope, key)] ?: return null
        return if (raw === NullSentinel) null else raw as? T
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> getOrDefault(scope: String, key: String, default: () -> T): T {
        val raw = entries[fullKey(scope, key)] ?: return default()
        return if (raw === NullSentinel) null as T else raw as T
    }

    fun set(scope: String, key: String, value: Any?) {
        if (!isScopeActive(scope)) return
        entries[fullKey(scope, key)] = value ?: NullSentinel
    }

    fun getListScroll(scope: String, key: String): ListScrollPos {
        return get<ListScrollPos>(scope, key) ?: ListScrollPos(0, 0)
    }

    fun setListScroll(scope: String, key: String, index: Int, offset: Int) {
        if (!isScopeActive(scope)) return
        entries[fullKey(scope, key)] = ListScrollPos(
            index = index.coerceAtLeast(0),
            offset = offset.coerceAtLeast(0)
        )
    }

    fun getScrollValue(scope: String, key: String): Int {
        return get<Int>(scope, key) ?: 0
    }

    fun setScrollValue(scope: String, key: String, value: Int) {
        if (!isScopeActive(scope)) return
        entries[fullKey(scope, key)] = value.coerceAtLeast(0)
    }

    fun clearScope(scope: String) {
        retiredScopes.remove(scope)
        revealedByScope.remove(scope)
        val prefix = "$scope::"
        val iterator = entries.keys.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().startsWith(prefix)) {
                iterator.remove()
            }
        }
    }

    fun clearAll() {
        trackingActiveScopes = false
        activeScopes = emptySet()
        retiredScopes.clear()
        revealedByScope.clear()
        entries.clear()
    }
}

@Composable
fun currentNavScopeKey(): String {
    val owner = LocalViewModelStoreOwner.current
    return remember(owner) {
        when (owner) {
            is NavBackStackEntry -> owner.id
            null -> "global"
            else -> "owner_${System.identityHashCode(owner)}"
        }
    }
}

/**
 * Remembers transient UI state (tab, filter, expanded ID/set, query, toggle) in memory
 * for the lifetime of the current navigation back-stack entry.
 *
 * Survives forward navigation -> Back, resets when popped, never written to disk.
 */
@Composable
fun <T> rememberNavState(
    key: String,
    default: () -> T
): MutableState<T> {
    val scope = currentNavScopeKey()
    val state = remember(scope, key) {
        mutableStateOf(NavSessionState.getOrDefault(scope, key, default))
    }
    LaunchedEffect(scope, key, state.value) {
        NavSessionState.set(scope, key, state.value)
    }
    DisposableEffect(scope, key) {
        onDispose {
            NavSessionState.set(scope, key, state.value)
        }
    }
    return state
}

/**
 * Remembers a [ScrollState] strictly in memory for the current navigation back-stack entry.
 */
@Composable
fun rememberNavScrollState(
    key: String,
    isReady: Boolean = true
): ScrollState {
    val scope = currentNavScopeKey()
    val savedInitial = remember(scope, key) {
        NavSessionState.getScrollValue(scope, key)
    }
    val state = remember(scope, key) {
        ScrollState(initial = if (isReady) savedInitial else 0)
    }
    var restored by remember(scope, key) {
        mutableStateOf(isReady || savedInitial == 0)
    }

    LaunchedEffect(scope, key, isReady) {
        if (!restored && isReady) {
            val target = NavSessionState.getScrollValue(scope, key)
            if (target > 0) {
                state.scrollTo(target.coerceAtMost(state.maxValue.coerceAtLeast(target)))
            }
            restored = true
        }
    }

    LaunchedEffect(state, scope, key, isReady, restored) {
        if (!isReady || !restored) return@LaunchedEffect
        snapshotFlow { state.value }
            .distinctUntilChanged()
            .collect { value ->
                NavSessionState.setScrollValue(scope, key, value)
            }
    }

    DisposableEffect(state, scope, key, isReady, restored) {
        onDispose {
            if (isReady && restored) {
                NavSessionState.setScrollValue(scope, key, state.value)
            }
        }
    }

    return state
}

/**
 * Remembers a [LazyListState] strictly in memory for the current navigation back-stack entry.
 * Handles async-loaded lists cleanly so scroll offsets are restored once items are ready
 * instead of being clamped/overwritten at (0, 0).
 */
@Composable
fun rememberNavLazyListState(
    key: String,
    isReady: Boolean = true,
    itemCount: Int = Int.MAX_VALUE
): LazyListState {
    val scope = currentNavScopeKey()
    val saved = remember(scope, key) {
        NavSessionState.getListScroll(scope, key)
    }
    val hasItems = isReady && itemCount > 0
    val state = remember(scope, key) {
        if (hasItems && (saved.index > 0 || saved.offset > 0)) {
            val clampedIdx = if (itemCount == Int.MAX_VALUE) saved.index else saved.index.coerceIn(0, itemCount - 1)
            LazyListState(firstVisibleItemIndex = clampedIdx, firstVisibleItemScrollOffset = saved.offset)
        } else {
            LazyListState(firstVisibleItemIndex = 0, firstVisibleItemScrollOffset = 0)
        }
    }
    var restored by remember(scope, key) {
        mutableStateOf(hasItems || (saved.index == 0 && saved.offset == 0))
    }

    LaunchedEffect(scope, key, hasItems, itemCount) {
        if (!restored && hasItems) {
            val target = NavSessionState.getListScroll(scope, key)
            if (target.index > 0 || target.offset > 0) {
                val clampedIdx = if (itemCount == Int.MAX_VALUE) target.index else target.index.coerceIn(0, itemCount - 1)
                state.scrollToItem(clampedIdx, target.offset)
            }
            restored = true
        }
    }

    LaunchedEffect(state, scope, key, hasItems, restored) {
        if (!hasItems || !restored) return@LaunchedEffect
        snapshotFlow {
            if (state.isScrollInProgress) null
            else state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset
        }
            .distinctUntilChanged()
            .collect { pos ->
                if (pos != null) {
                    NavSessionState.setListScroll(scope, key, pos.first, pos.second)
                }
            }
    }

    DisposableEffect(state, scope, key, hasItems, restored) {
        onDispose {
            if (hasItems && restored) {
                NavSessionState.setListScroll(
                    scope,
                    key,
                    state.firstVisibleItemIndex,
                    state.firstVisibleItemScrollOffset
                )
            }
        }
    }

    return state
}

/**
 * Remembers a [LazyGridState] strictly in memory for the current navigation back-stack entry.
 */
@Composable
fun rememberNavLazyGridState(
    key: String,
    isReady: Boolean = true,
    itemCount: Int = Int.MAX_VALUE
): LazyGridState {
    val scope = currentNavScopeKey()
    val saved = remember(scope, key) {
        NavSessionState.getListScroll(scope, key)
    }
    val hasItems = isReady && itemCount > 0
    val state = remember(scope, key) {
        if (hasItems && (saved.index > 0 || saved.offset > 0)) {
            val clampedIdx = if (itemCount == Int.MAX_VALUE) saved.index else saved.index.coerceIn(0, itemCount - 1)
            LazyGridState(firstVisibleItemIndex = clampedIdx, firstVisibleItemScrollOffset = saved.offset)
        } else {
            LazyGridState(firstVisibleItemIndex = 0, firstVisibleItemScrollOffset = 0)
        }
    }
    var restored by remember(scope, key) {
        mutableStateOf(hasItems || (saved.index == 0 && saved.offset == 0))
    }

    LaunchedEffect(scope, key, hasItems, itemCount) {
        if (!restored && hasItems) {
            val target = NavSessionState.getListScroll(scope, key)
            if (target.index > 0 || target.offset > 0) {
                val clampedIdx = if (itemCount == Int.MAX_VALUE) target.index else target.index.coerceIn(0, itemCount - 1)
                state.scrollToItem(clampedIdx, target.offset)
            }
            restored = true
        }
    }

    LaunchedEffect(state, scope, key, hasItems, restored) {
        if (!hasItems || !restored) return@LaunchedEffect
        snapshotFlow {
            if (state.isScrollInProgress) null
            else state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset
        }
            .distinctUntilChanged()
            .collect { pos ->
                if (pos != null) {
                    NavSessionState.setListScroll(scope, key, pos.first, pos.second)
                }
            }
    }

    DisposableEffect(state, scope, key, hasItems, restored) {
        onDispose {
            if (hasItems && restored) {
                NavSessionState.setListScroll(
                    scope,
                    key,
                    state.firstVisibleItemIndex,
                    state.firstVisibleItemScrollOffset
                )
            }
        }
    }

    return state
}
