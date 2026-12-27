package com.example.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable

/**
 * Scroll-state helpers delegating to pure in-memory [NavSessionState].
 *
 * Exact scroll positions are preserved strictly in RAM while the screen remains on the
 * navigation back stack (so pressing Back restores the exact scroll position), and are
 * automatically discarded when popped or when the app restarts.
 * Nothing is written to SharedPreferences, DataStore, or any database.
 */
@Composable
fun rememberPersistentScrollState(
    key: String,
    isReady: Boolean = true
): ScrollState = rememberNavScrollState(key = key, isReady = isReady)

@Composable
fun rememberPersistentLazyListState(
    key: String,
    isReady: Boolean = true,
    itemCount: Int = Int.MAX_VALUE
): LazyListState = rememberNavLazyListState(key = key, isReady = isReady, itemCount = itemCount)

@Composable
fun rememberPersistentLazyGridState(
    key: String,
    isReady: Boolean = true,
    itemCount: Int = Int.MAX_VALUE
): LazyGridState = rememberNavLazyGridState(key = key, isReady = isReady, itemCount = itemCount)
