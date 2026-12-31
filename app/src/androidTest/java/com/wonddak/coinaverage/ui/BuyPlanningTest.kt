package com.wonddak.coinaverage.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.wonddak.coinaverage.room.*
import com.wonddak.coinaverage.ui.view.TradeSheet
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BuyPlanningTest {
    @get:Rule val compose = createComposeRule()

    private fun enter(label: String, input: String) {
        compose.onNodeWithText(label).performScrollTo().performTextReplacement(input)
    }

    @Test fun planWithoutExistingPurchases() {
        val item = CoinInfoAndCoinDetail(CoinInfo(1, "신규", true), listOf(CoinDetail(1, 1)))
        compose.setContent { TradeSheet(item) {} }
        compose.onNodeWithText("매수 계획").performClick()
        enter("매수가 (원)", "7000")
        enter("투자 예산 (원)", "500000")
        compose.onNodeWithText("71주").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("3,000원").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("분할 매수").performScrollTo().performClick()
        enter("총 투자 예산 (원)", "60000")
        enter("첫 매수가 (원)", "10000")
        enter("회차별 가격 하락폭 (원)", "0")
        compose.onNodeWithText("직접 설정").performScrollTo().performClick()
        enter("3차 비중", "4")
        compose.onNodeWithText("4주").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("예산 역산").performScrollTo().performClick()
        compose.onNodeWithText("71주").performScrollTo().assertIsDisplayed()
        assertEquals(0, item.coinDetailList.single().coinCount.signum())
    }
}
