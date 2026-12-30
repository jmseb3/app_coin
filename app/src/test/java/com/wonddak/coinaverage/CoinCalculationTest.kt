package com.wonddak.coinaverage

import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.room.CoinInfo
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoinCalculationTest {
    @Test
    fun averageIsZeroWhenTotalCountIsZero() {
        val coin = CoinInfoAndCoinDetail(
            CoinInfo(1, "Coin"),
            listOf(CoinDetail(1, 1, coinPrice = 150f))
        )

        assertEquals(0f, coin.getAvg(), 0f)
        assertEquals(0f, coin.copy(coinDetailList = emptyList()).getAvg(), 0f)
    }

    @Test
    fun averageUsesPriceWeightedByQuantity() {
        val coin = CoinInfoAndCoinDetail(
            CoinInfo(1, "Coin"),
            listOf(CoinDetail(1, 1, 100f, 1f), CoinDetail(2, 1, 200f, 3f))
        )

        assertEquals(175f, coin.getAvg(), 0f)
        val largeTrade = CoinDetail(3, 1, 1e30f, 1e10f)
        assertEquals(largeTrade.coinPrice, coin.copy(coinDetailList = listOf(largeTrade)).getAvg(), 0f)
    }

    @Test
    fun savedPriceAndCountAreEditableDecimalStrings() {
        val detail = CoinDetail(1, 1, coinPrice = 1e8f, coinCount = 1e-8f)

        assertEquals("100000000", detail.getPriceString())
        assertEquals("0.000000010", detail.getCountString())
        assertEquals(detail.coinPrice, detail.getPriceString().toFloat(), 0f)
        assertEquals(detail.coinCount, detail.getCountString().toFloat(), 0f)
    }

    @Test
    fun recoveryRateHandlesDecimalLossesNearOneHundredPercent() {
        assertEquals("0.00".toBigDecimal(), "0".toRecoveryRate())
        assertEquals("11.11".toBigDecimal(), "10".toRecoveryRate())
        assertEquals("0.50".toBigDecimal(), ".5".toRecoveryRate())
        assertEquals("99999999900.00".toBigDecimal(), "99.9999999".toRecoveryRate())
    }

    @Test
    fun invalidLossesHaveNoRecoveryRate() {
        for (input in listOf("", ".", "-1", "100", "101", "NaN", "Infinity", "1e1", "1..0")) {
            assertNull(input, input.toRecoveryRate())
        }
    }
}
