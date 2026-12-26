package com.example.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Scroll-state helpers kept for API compatibility across screens.
 *
 * Exact pixel/item scroll offsets are intentionally NOT persisted or restored:
 * every section and topic opens cleanly from the beginning (position 0, 0),
 * eliminating per-screen SharedPreferences I/O and snapshotFlow overhead.
 * Section/topic-level progress is tracked separately via `StudyProgressStore.saveLastVisitedSection`
 * and `HomeWorkspaceStore.recordActivity`.
 */
@Composable
fun rememberPersistentScrollState(
    key: String,
    isReady: Boolean = true
): ScrollState = remember(key) { ScrollState(initial = 0) }

@Composable
fun rememberPersistentLazyListState(
    key: String,
    isReady: Boolean = true,
    itemCount: Int = Int.MAX_VALUE
): LazyListState = remember(key) { LazyListState(0, 0) }

@Composable
fun rememberPersistentLazyGridState(
    key: String,
    isReady: Boolean = true,
    itemCount: Int = Int.MAX_VALUE
): LazyGridState = remember(key) { LazyGridState(0, 0) }
