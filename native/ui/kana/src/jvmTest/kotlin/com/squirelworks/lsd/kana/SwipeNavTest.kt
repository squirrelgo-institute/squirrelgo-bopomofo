
package com.squirelworks.lsd.kana

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SwipeNavStepTest {
    @Test
    fun swipeLeftIsPreviousAndSwipeRightIsNext() {
        assertEquals(-1, swipeNavStep(-200f, 100f))
        assertEquals(1, swipeNavStep(200f, 100f))
        assertEquals(0, swipeNavStep(40f, 100f))
        assertEquals(0, swipeNavStep(-40f, 100f))
    }
}

class SwipeNavUiTest {
    private val scripts = parseKanaScripts(java.io.File("../../build/generated-bopomofo/bopomofo.json").readText())
    private val strokes = parseKanaStrokes(java.io.File("../../build/generated-bopomofo/bopomofo-strokes.json").readText())

    @OptIn(ExperimentalTestApi::class)
    private fun androidx.compose.ui.test.ComposeUiTest.openFirstDetail() {
        setContent { KanaApp(title = "SquirrelGo Bopomofo", scripts = scripts, strokes = strokes, dark = false) }
        waitForIdle()
        onAllNodesWithText("Zhuyin (Bopomofo)")[0].performClick()
        waitForIdle()
        onNodeWithText("ㄅ ㄆ ㄇ ㄈ").performClick()
        waitForIdle()
        onAllNodesWithText("bo", substring = false)[0].performClick()
        waitForIdle()
        onNodeWithText("unaspirated b, lips together", substring = false).assertExists("bo detail")
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun detailScreenSwipesLeftToPreviousAndRightToNext() = runComposeUiTest {
        openFirstDetail()

        // Swipe right: forward to the next symbol (bo -> po).
        onRoot().performTouchInput { swipe(Offset(width * 0.6f, height * 0.6f), Offset(width * 0.9f, height * 0.6f), 300) }
        waitForIdle()
        onNodeWithText("aspirated p, strong puff", substring = false).assertExists("po detail")

        // Swipe right again: po -> mo.
        onRoot().performTouchInput { swipe(Offset(width * 0.6f, height * 0.6f), Offset(width * 0.9f, height * 0.6f), 300) }
        waitForIdle()
        onNodeWithText("m, lips closed then open", substring = false).assertExists("mo detail")

        // Swipe left: back to the previous symbol (mo -> po).
        onRoot().performTouchInput { swipe(Offset(width * 0.9f, height * 0.6f), Offset(width * 0.6f, height * 0.6f), 300) }
        waitForIdle()
        onNodeWithText("aspirated p, strong puff", substring = false).assertExists("po detail")
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun writeScreenSwipesTheSameWay() = runComposeUiTest {
        openFirstDetail()
        onNodeWithText("Write it").performScrollTo().performClick()
        waitForIdle()
        onNodeWithText("Write bo").assertIsDisplayed()
        // Swipe below the pad, near the top, so the pad's drawing does not take it.
        // Swipe right: forward to the next item.
        onRoot().performTouchInput { swipe(Offset(width * 0.25f, height * 0.12f), Offset(width * 0.75f, height * 0.12f), 300) }
        waitForIdle()
        onNodeWithText("Zhuyin (Bopomofo) · 2 of 4").assertIsDisplayed()

        // Swipe left: back to the previous item.
        onRoot().performTouchInput { swipe(Offset(width * 0.75f, height * 0.12f), Offset(width * 0.25f, height * 0.12f), 300) }
        waitForIdle()
        onNodeWithText("Zhuyin (Bopomofo) · 1 of 4").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun drawingOnTheWritePadDoesNotNavigate() = runComposeUiTest {
        openFirstDetail()
        onNodeWithText("Write it").performScrollTo().performClick()
        waitForIdle()
        onNodeWithText("Write bo").assertIsDisplayed()

        // A long horizontal stroke on the pad is handwriting, not a swipe.
        onRoot().performTouchInput { swipe(Offset(width * 0.3f, height * 0.5f), Offset(width * 0.8f, height * 0.5f), 300) }
        waitForIdle()
        onNodeWithText("Write bo").assertIsDisplayed()
        onAllNodesWithText("Write po").assertCountEquals(0)
    }
}
