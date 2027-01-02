package com.example

import com.example.ui.components.computeDepthScrollMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DepthScrollEffectTest {

    @Test
    fun topOfPage_topCardsAreFullOpacityAndNormalScale() {
        val viewportHeight = 2000f
        listOf(70f, 240f, 440f, 700f, 900f).forEach { y ->
            val m = computeDepthScrollMetrics(
                itemCenterY = y,
                viewportHeight = viewportHeight,
                firstVisibleItemIndex = 0,
                firstVisibleItemScrollOffset = 0,
                canScrollForward = true,
                lastVisibleItemIndex = 12,
                lastVisibleItemBottom = 2150,
                totalItemsCount = 60,
                maxContentBottom = 1900f
            )
            assertEquals("Top item at y=$y should be full opacity", 1f, m.alpha, 0.0001f)
            assertEquals("Top item at y=$y should be normal scale", 1f, m.scale, 0.0001f)
        }
    }

    @Test
    fun midScroll_focusesCenterCardAndSoftensOuterEdges() {
        val viewportHeight = 2000f
        val center = computeDepthScrollMetrics(
            itemCenterY = viewportHeight * 0.46f,
            viewportHeight = viewportHeight,
            firstVisibleItemIndex = 8,
            firstVisibleItemScrollOffset = 60,
            canScrollForward = true,
            lastVisibleItemIndex = 20,
            lastVisibleItemBottom = 2100,
            totalItemsCount = 60,
            maxContentBottom = 1900f
        )
        val topEdge = computeDepthScrollMetrics(
            itemCenterY = 40f,
            viewportHeight = viewportHeight,
            firstVisibleItemIndex = 8,
            firstVisibleItemScrollOffset = 60,
            canScrollForward = true,
            lastVisibleItemIndex = 20,
            lastVisibleItemBottom = 2100,
            totalItemsCount = 60,
            maxContentBottom = 1900f
        )

        assertTrue(center.scale > 1.005f && center.scale <= 1.02f)
        assertEquals(1f, center.alpha, 0.0001f)

        assertTrue(topEdge.scale < 0.98f && topEdge.scale >= 0.95f)
        assertTrue(topEdge.alpha < 0.90f && topEdge.alpha >= 0.78f)
    }

    @Test
    fun bottomOfPage_footerAndLastCardSettleAtFullOpacityAndNormalScale() {
        val viewportHeight = 2000f
        val bottom = computeDepthScrollMetrics(
            itemCenterY = 1850f,
            viewportHeight = viewportHeight,
            firstVisibleItemIndex = 48,
            firstVisibleItemScrollOffset = 120,
            canScrollForward = false,
            lastVisibleItemIndex = 59,
            lastVisibleItemBottom = 1900,
            totalItemsCount = 60,
            maxContentBottom = 1900f
        )

        assertEquals(1f, bottom.alpha, 0.0001f)
        assertEquals(1f, bottom.scale, 0.0001f)
    }

    @Test
    fun midScroll_whenIdle_returnsExactNormalScaleAndOpacity() {
        val viewportHeight = 2000f
        listOf(40f, 320f, 920f, 1520f, 1860f).forEach { y ->
            val idle = computeDepthScrollMetrics(
                itemCenterY = y,
                viewportHeight = viewportHeight,
                firstVisibleItemIndex = 8,
                firstVisibleItemScrollOffset = 60,
                canScrollForward = true,
                lastVisibleItemIndex = 20,
                lastVisibleItemBottom = 2100,
                totalItemsCount = 60,
                maxContentBottom = 1900f,
                activity = 0f
            )
            assertEquals("Idle card at y=$y should be normal scale", 1f, idle.scale, 0.0001f)
            assertEquals("Idle card at y=$y should be full opacity", 1f, idle.alpha, 0.0001f)
        }
    }

    @Test
    fun midScroll_blendsSmoothlyWithScrollActivity() {
        val viewportHeight = 2000f
        val partial = computeDepthScrollMetrics(
            itemCenterY = 40f,
            viewportHeight = viewportHeight,
            firstVisibleItemIndex = 8,
            firstVisibleItemScrollOffset = 60,
            canScrollForward = true,
            lastVisibleItemIndex = 20,
            lastVisibleItemBottom = 2100,
            totalItemsCount = 60,
            maxContentBottom = 1900f,
            activity = 0.5f
        )
        val full = computeDepthScrollMetrics(
            itemCenterY = 40f,
            viewportHeight = viewportHeight,
            firstVisibleItemIndex = 8,
            firstVisibleItemScrollOffset = 60,
            canScrollForward = true,
            lastVisibleItemIndex = 20,
            lastVisibleItemBottom = 2100,
            totalItemsCount = 60,
            maxContentBottom = 1900f,
            activity = 1f
        )

        assertTrue(partial.scale > full.scale && partial.scale < 1f)
        assertTrue(partial.alpha > full.alpha && partial.alpha < 1f)
    }
}
