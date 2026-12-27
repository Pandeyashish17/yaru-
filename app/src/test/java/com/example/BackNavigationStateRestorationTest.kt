package com.example

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.NavSessionState
import com.example.ui.components.rememberNavLazyListState
import com.example.ui.components.rememberNavState
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BackNavigationStateRestorationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var context: Context

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        context = app
        NavSessionState.clearAll()
        StudyProgressStore.clearAll(context)
        context.getSharedPreferences("yaru_search_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        NavSessionState.clearAll()
        StudyProgressStore.clearAll(context)
        context.getSharedPreferences("yaru_search_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun navSessionState_handlesNullableScopesAndRestartClear() {
        NavSessionState.retainOnlyScopes(setOf("scope_a", "scope_b"))

        // Initially unset -> returns default
        val unset = NavSessionState.getOrDefault<String?>("scope_a", "expanded") { "default_id" }
        assertEquals("default_id", unset)

        // Explicitly set to null (collapsed) -> must NOT fall back to default
        NavSessionState.set("scope_a", "expanded", null)
        assertTrue(NavSessionState.hasKey("scope_a", "expanded"))
        assertNull(NavSessionState.getOrDefault<String?>("scope_a", "expanded") { "default_id" })

        // Separate scopes stay isolated
        NavSessionState.setListScroll("scope_a", "list", index = 14, offset = 32)
        NavSessionState.setListScroll("scope_b", "list", index = 3, offset = 8)
        assertEquals(NavSessionState.ListScrollPos(14, 32), NavSessionState.getListScroll("scope_a", "list"))
        assertEquals(NavSessionState.ListScrollPos(3, 8), NavSessionState.getListScroll("scope_b", "list"))

        // Popping scope_b removes its state and ignores stale writes
        NavSessionState.retainOnlyScopes(setOf("scope_a"))
        assertEquals(NavSessionState.ListScrollPos(0, 0), NavSessionState.getListScroll("scope_b", "list"))
        NavSessionState.setListScroll("scope_b", "list", index = 99, offset = 50)
        assertEquals(NavSessionState.ListScrollPos(0, 0), NavSessionState.getListScroll("scope_b", "list"))

        // scope_a remains intact
        assertEquals(NavSessionState.ListScrollPos(14, 32), NavSessionState.getListScroll("scope_a", "list"))

        // Simulated app restart clears everything
        NavSessionState.clearAll()
        assertFalse(NavSessionState.hasKey("scope_a", "expanded"))
        assertEquals(NavSessionState.ListScrollPos(0, 0), NavSessionState.getListScroll("scope_a", "list"))
    }

    @Test
    fun grammarViewModel_keepsSearchScrollInMemoryOnly_andResetsOnRestart() {
        val prefs = context.getSharedPreferences("yaru_search_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("active_search_query", "먹다")
            .putString("active_search_committed_query", "먹다")
            .putString("active_search_tab", "ALL")
            .putInt("active_search_scroll_index", 17)
            .putInt("active_search_scroll_offset", 44)
            .commit()

        val vm = GrammarViewModel(app)

        // Legacy persisted scroll keys must be cleaned and NOT restored on startup
        assertEquals(0, vm.searchSession.value.scrollIndex)
        assertEquals(0, vm.searchSession.value.scrollOffset)
        assertFalse(prefs.contains("active_search_scroll_index"))
        assertFalse(prefs.contains("active_search_scroll_offset"))

        // Updating scroll keeps it in memory for Back navigation, never writes to SharedPreferences
        vm.updateSearchScroll(query = "먹다", tabName = "ALL", index = 9, offset = 25)
        assertEquals(9, vm.searchSession.value.scrollIndex)
        assertEquals(25, vm.searchSession.value.scrollOffset)
        assertFalse(prefs.contains("active_search_scroll_index"))
        assertFalse(prefs.contains("active_search_scroll_offset"))

        // Fresh ViewModel (simulated app restart) starts at scroll (0, 0) while keeping query/tab
        val restartedVm = GrammarViewModel(app)
        assertEquals("먹다", restartedVm.searchSession.value.query)
        assertEquals("ALL", restartedVm.searchSession.value.selectedTabName)
        assertEquals(0, restartedVm.searchSession.value.scrollIndex)
        assertEquals(0, restartedVm.searchSession.value.scrollOffset)
    }

    @Test
    fun navHost_restoresScrollTabAndCollapsedItemOnBack_andClearsWhenPopped() {
        lateinit var navController: NavHostController

        composeRule.setContent {
            MaterialTheme {
                val nc = rememberNavController()
                navController = nc
                LaunchedEffect(nc) {
                    nc.currentBackStack.collect { entries ->
                        NavSessionState.retainOnlyScopes(entries.mapTo(HashSet()) { it.id })
                    }
                }
                NavHost(navController = nc, startDestination = "root") {
                    composable("root") {
                        Button(
                            onClick = { nc.navigate("list") },
                            modifier = Modifier.testTag("open_list")
                        ) {
                            Text("Open List")
                        }
                    }
                    composable("list") {
                        var selectedTab by rememberNavState("tab") { 0 }
                        var expandedId by rememberNavState<String?>("expanded") { "item_0" }
                        val listState = rememberNavLazyListState("list_scroll", isReady = true, itemCount = 50)
                        val scope = androidx.compose.runtime.rememberCoroutineScope()
                        Column(Modifier.fillMaxSize()) {
                            Text("tab=$selectedTab", modifier = Modifier.testTag("tab_label"))
                            Text("expanded=${expandedId ?: "none"}", modifier = Modifier.testTag("expanded_label"))
                            Text(
                                "scroll=${listState.firstVisibleItemIndex}:${listState.firstVisibleItemScrollOffset}",
                                modifier = Modifier.testTag("scroll_label")
                            )
                            Button(
                                onClick = {
                                    selectedTab = 2
                                    expandedId = null
                                    scope.launch {
                                        listState.scrollToItem(12, 10)
                                    }
                                },
                                modifier = Modifier.testTag("mutate_state")
                            ) {
                                Text("Mutate")
                            }
                            Button(
                                onClick = { nc.navigate("detail") },
                                modifier = Modifier.testTag("open_detail")
                            ) {
                                Text("Detail")
                            }
                            LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
                                items((0 until 50).toList(), key = { it }) { idx ->
                                    Text(
                                        text = "Row $idx",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    )
                                }
                            }
                        }
                    }
                    composable("detail") {
                        Button(
                            onClick = { nc.popBackStack() },
                            modifier = Modifier.testTag("back_from_detail")
                        ) {
                            Text("Back")
                        }
                    }
                }
            }
        }

        // Enter list screen
        composeRule.onNodeWithTag("open_list").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_label").assertTextEquals("tab=0")
        composeRule.onNodeWithTag("expanded_label").assertTextEquals("expanded=item_0")

        // Change tab, collapse initially expanded item to null, scroll down to index 12
        composeRule.onNodeWithTag("mutate_state").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_label").assertTextEquals("tab=2")
        composeRule.onNodeWithTag("expanded_label").assertTextEquals("expanded=none")
        composeRule.onNodeWithTag("scroll_label").assertTextEquals("scroll=12:10")

        // Navigate forward to detail, then press Back
        composeRule.onNodeWithTag("open_detail").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("back_from_detail").performClick()
        composeRule.waitForIdle()

        // Exact transient state must be restored
        composeRule.onNodeWithTag("tab_label").assertTextEquals("tab=2")
        composeRule.onNodeWithTag("expanded_label").assertTextEquals("expanded=none")
        composeRule.onNodeWithTag("scroll_label").assertTextEquals("scroll=12:10")

        // Pop list screen completely back to root, then re-open list -> must reset to defaults
        composeRule.runOnIdle { navController.popBackStack() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("open_list").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_label").assertTextEquals("tab=0")
        composeRule.onNodeWithTag("expanded_label").assertTextEquals("expanded=item_0")
        composeRule.onNodeWithTag("scroll_label").assertTextEquals("scroll=0:0")
    }

    @Test
    fun navLazyListState_restoresScrollAfterAsyncLoadCompletes() {
        var loaded by mutableStateOf(false)
        lateinit var navController: NavHostController

        composeRule.setContent {
            MaterialTheme {
                val nc = rememberNavController()
                navController = nc
                LaunchedEffect(nc) {
                    nc.currentBackStack.collect { entries ->
                        NavSessionState.retainOnlyScopes(entries.mapTo(HashSet()) { it.id })
                    }
                }
                NavHost(navController = nc, startDestination = "async") {
                    composable("async") {
                        val items = if (loaded) (0 until 40).toList() else emptyList()
                        val listState = rememberNavLazyListState(
                            key = "async_list",
                            isReady = loaded,
                            itemCount = items.size
                        )
                        Column(Modifier.fillMaxSize()) {
                            Text(
                                "pos=${listState.firstVisibleItemIndex}:${listState.firstVisibleItemScrollOffset}",
                                modifier = Modifier.testTag("async_pos")
                            )
                            Button(
                                onClick = { nc.navigate("other") },
                                modifier = Modifier.testTag("go_other")
                            ) {
                                Text("Other")
                            }
                            LaunchedEffect(Unit) {
                                // Only read state here; no auto-scroll on return
                            }
                            val scope = androidx.compose.runtime.rememberCoroutineScope()
                            Button(
                                onClick = {
                                    scope.launch {
                                        listState.scrollToItem(15, 20)
                                    }
                                },
                                modifier = Modifier.testTag("scroll_down")
                            ) {
                                Text("Scroll")
                            }
                            LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
                                items(items, key = { it }) { idx ->
                                    Text("Item $idx", modifier = Modifier.fillMaxWidth().height(48.dp))
                                }
                            }
                        }
                    }
                    composable("other") {
                        Button(
                            onClick = { nc.popBackStack() },
                            modifier = Modifier.testTag("go_back")
                        ) {
                            Text("Back")
                        }
                    }
                }
            }
        }

        // Initial load and user scroll to (15, 20)
        composeRule.runOnIdle { loaded = true }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("scroll_down").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("async_pos").assertTextEquals("pos=15:20")

        // Navigate forward, then simulate async reload starting from loaded = false on Back
        composeRule.onNodeWithTag("go_other").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { loaded = false }
        composeRule.onNodeWithTag("go_back").performClick()
        composeRule.waitForIdle()

        // Complete async reload: list must restore back to (15, 20) instead of resetting to (0, 0)
        composeRule.runOnIdle { loaded = true }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("async_pos").assertTextEquals("pos=15:20")
    }
}
