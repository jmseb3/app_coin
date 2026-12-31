package com.wonddak.coinaverage.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.input.ImeAction
import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.ui.view.MainItemRow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PurchaseCardTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun destructiveActionsRequireConfirmation() {
        val actions = mutableListOf<String>()
        compose.setContent {
            MainItemRow(
                item = CoinDetail(1, 1, 10.toBigDecimal(), 2.toBigDecimal()),
                position = 1,
                dec = "#,##0.00",
                leftImeAction = ImeAction.Next,
                rightImeAction = ImeAction.Done,
                onFocus = {},
                actionReset = { actions.add("reset") },
                actionDelete = { actions.add("delete") },
                updatePrice = {},
                updateCount = {}
            )
        }
        fun openMenu(label: String) {
            compose.onNodeWithContentDescription("매수 기록 1 더보기").performClick()
            compose.onNodeWithText(label).assertIsDisplayed().performClick()
        }
        openMenu("행 삭제")
        compose.onNodeWithText("취소").performClick()
        compose.runOnIdle { assertEquals(emptyList<String>(), actions) }
        openMenu("입력값 초기화")
        compose.onNodeWithText("초기화").performClick()
        compose.runOnIdle { assertEquals(listOf("reset"), actions) }
        openMenu("행 삭제")
        compose.onNodeWithText("삭제").performClick()
        compose.runOnIdle { assertEquals(listOf("reset", "delete"), actions) }
    }
}
