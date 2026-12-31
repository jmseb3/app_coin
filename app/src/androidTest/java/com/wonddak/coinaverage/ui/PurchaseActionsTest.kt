package com.wonddak.coinaverage.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.ui.view.PurchaseActions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PurchaseActionsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun narrowPhone() = checkActions(320, 1f)
    @Test fun largeTextOnCoverScreen() = checkActions(280, 1.5f)
    @Test fun maximumFontScale() = checkActions(280, 2f)

    private fun checkActions(width: Int, scale: Float) {
        val clicks = mutableListOf<Int>()
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(2f, scale)) {
                Box(Modifier.width((width - 20).dp)) {
                    PurchaseActions({ clicks.add(1) }, { clicks.add(2) }, { clicks.add(3) })
                }
            }
        }
        listOf("행 추가", "모의 계산", "전체 초기화").forEach { label ->
            compose.onNodeWithText(label, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { getLayout ->
                    val results = mutableListOf<TextLayoutResult>()
                    check(getLayout(results))
                    val layout = results.single()
                    assertEquals(label, 1, layout.lineCount)
                    assertFalse(label, layout.isLineEllipsized(0))
                    assertFalse(label, layout.didOverflowHeight)
                    val textWidth = layout.getLineRight(0) - layout.getLineLeft(0)
                    assertTrue(label, textWidth <= layout.size.width + 1f)
                }
            compose.onNodeWithText(label).assertIsDisplayed().performClick()
        }
        compose.runOnIdle { assertEquals(listOf(1, 2, 3), clicks) }
    }
}
