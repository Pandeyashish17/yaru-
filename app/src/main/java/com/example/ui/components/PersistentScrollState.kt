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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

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

    // Save only when scrolling settles (never on every pixel during drag/fling)
    LaunchedEffect(key, scrollState) {
        snapshotFlow { scrollState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect {
                if (hasRestored) {
                    StudyProgressStore.saveScrollValue(context, key, scrollState.value)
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

    // Save only when scrolling settles (zero Pair allocations or SharedPreferences writes per pixel)
    LaunchedEffect(key, listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect {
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

    // Save only when scrolling settles (zero Pair allocations or SharedPreferences writes per pixel)
    LaunchedEffect(key, gridState) {
        snapshotFlow { gridState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect {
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
