package com.example.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import com.example.data.StudyProgressStore
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(FlowPreview::class)
@Composable
fun rememberPersistentScrollState(
    key: String,
    isReady: Boolean = true
): ScrollState {
    val context = LocalContext.current
    val scrollState = remember(key) { ScrollState(initial = 0) }
    var hasRestored by remember(key) { mutableStateOf(false) }

    LaunchedEffect(key, isReady) {
        if (isReady && !hasRestored) {
            val saved = StudyProgressStore.getScrollValue(context, key)
            if (saved > 0) {
                scrollState.scrollTo(saved)
            }
            hasRestored = true
        }
    }

    LaunchedEffect(key, scrollState) {
        snapshotFlow { scrollState.value }
            .distinctUntilChanged()
            .debounce(150L)
            .collect { value ->
                if (hasRestored) {
                    StudyProgressStore.saveScrollValue(context, key, value)
                }
            }
    }

    DisposableEffect(key, scrollState) {
        onDispose {
            if (hasRestored) {
                StudyProgressStore.saveScrollValue(context, key, scrollState.value)
            }
        }
    }

    return scrollState
}

@OptIn(FlowPreview::class)
@Composable
fun rememberPersistentLazyListState(
    key: String,
    isReady: Boolean = true,
    itemCount: Int = Int.MAX_VALUE
): LazyListState {
    val context = LocalContext.current
    val listState = remember(key) { LazyListState(0, 0) }
    var hasRestored by remember(key) { mutableStateOf(false) }

    LaunchedEffect(key, isReady, itemCount) {
        if (!hasRestored && isReady) {
            val (savedIdx, savedOffset) = StudyProgressStore.getScrollPosition(context, key)
            if (savedIdx == 0 && savedOffset == 0) {
                hasRestored = true
            } else if (itemCount > 0) {
                val safeIdx = savedIdx.coerceIn(0, (itemCount - 1).coerceAtLeast(0))
                val safeOffset = if (safeIdx == savedIdx) savedOffset else 0
                listState.scrollToItem(safeIdx, safeOffset)
                hasRestored = true
            }
        }
    }

    LaunchedEffect(key, listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .debounce(150L)
            .collect { (idx, off) ->
                if (hasRestored) {
                    StudyProgressStore.saveScrollPosition(context, key, idx, off)
                }
            }
    }

    DisposableEffect(key, listState) {
        onDispose {
            if (hasRestored) {
                StudyProgressStore.saveScrollPosition(
                    context,
                    key,
                    listState.firstVisibleItemIndex,
                    listState.firstVisibleItemScrollOffset
                )
            }
        }
    }

    return listState
}

@OptIn(FlowPreview::class)
@Composable
fun rememberPersistentLazyGridState(
    key: String,
    isReady: Boolean = true,
    itemCount: Int = Int.MAX_VALUE
): LazyGridState {
    val context = LocalContext.current
    val gridState = remember(key) { LazyGridState(0, 0) }
    var hasRestored by remember(key) { mutableStateOf(false) }

    LaunchedEffect(key, isReady, itemCount) {
        if (!hasRestored && isReady) {
            val (savedIdx, savedOffset) = StudyProgressStore.getScrollPosition(context, key)
            if (savedIdx == 0 && savedOffset == 0) {
                hasRestored = true
            } else if (itemCount > 0) {
                val safeIdx = savedIdx.coerceIn(0, (itemCount - 1).coerceAtLeast(0))
                val safeOffset = if (safeIdx == savedIdx) savedOffset else 0
                gridState.scrollToItem(safeIdx, safeOffset)
                hasRestored = true
            }
        }
    }

    LaunchedEffect(key, gridState) {
        snapshotFlow { gridState.firstVisibleItemIndex to gridState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .debounce(150L)
            .collect { (idx, off) ->
                if (hasRestored) {
                    StudyProgressStore.saveScrollPosition(context, key, idx, off)
                }
            }
    }

    DisposableEffect(key, gridState) {
        onDispose {
            if (hasRestored) {
                StudyProgressStore.saveScrollPosition(
                    context,
                    key,
                    gridState.firstVisibleItemIndex,
                    gridState.firstVisibleItemScrollOffset
                )
            }
        }
    }

    return gridState
}
