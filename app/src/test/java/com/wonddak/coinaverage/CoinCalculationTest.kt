package com.wonddak.coinaverage

import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.room.CoinInfo
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class CoinCalculationTest {
    @Test
    fun nonZeroQuantityNeverLooksEmpty() {
        assertEquals("0.00000001개", "0.000000010".toBigDecimal().toFormat(Const.DecFormat.Two, "개"))
        assertEquals("0", BigDecimal.ZERO.toFormat(Const.DecFormat.Zero))
    }

    @Test
    fun incompleteRowsDoNotDiluteAverage() {
        val coin = CoinInfoAndCoinDetail(CoinInfo(1, "BTC"), listOf(
            CoinDetail(1, 1, "123456.78".toBigDecimal(), 1000.toBigDecimal()),
            CoinDetail(2, 1, coinCount = 1000.toBigDecimal()),
            CoinDetail(3, 1, coinPrice = 20.toBigDecimal())
        ))
        assertEquals(1000.toBigDecimal(), coin.getAllCount())
        assertEquals("123456780.00".toBigDecimal(), coin.getTotalPriceSum())
        assertEquals("123456.78".toBigDecimal(), coin.getAvg())
        assertNull(coin.holding())
    }

    @Test
    fun averageIsZeroWhenTotalCountIsZero() {
        val coin = CoinInfoAndCoinDetail(
            CoinInfo(1, "Coin"),
            listOf(CoinDetail(1, 1, coinPrice = 150.toBigDecimal()))
        )

        assertEquals(BigDecimal.ZERO, coin.getAvg())
        assertEquals(BigDecimal.ZERO, coin.copy(coinDetailList = emptyList()).getAvg())
    }

    @Test
    fun averageUsesPriceWeightedByQuantity() {
        val coin = CoinInfoAndCoinDetail(
            CoinInfo(1, "Coin"),
            listOf(
                CoinDetail(1, 1, 100.toBigDecimal(), 1.toBigDecimal()),
                CoinDetail(2, 1, 200.toBigDecimal(), 3.toBigDecimal())
            )
        )

        assertEquals(175.toBigDecimal(), coin.getAvg())
        val largeTrade = CoinDetail(3, 1, "1e30".toBigDecimal(), "1e10".toBigDecimal())
        val average = coin.copy(coinDetailList = listOf(largeTrade)).getAvg()
        assertEquals(0, largeTrade.coinPrice.compareTo(average))
    }

    @Test
    fun savedPriceAndCountAreEditableDecimalStrings() {
        val detail = CoinDetail(1, 1, coinPrice = 100000000.toBigDecimal(), coinCount = "0.000000010".toBigDecimal())

        assertEquals("100000000", detail.getPriceString())
        assertEquals("0.000000010", detail.getCountString())
        assertEquals(detail.coinPrice, detail.getPriceString().toBigDecimal())
        assertEquals(detail.coinCount, detail.getCountString().toBigDecimal())
    }

    @Test
    fun smallPriceChangesAndFractionalQuantitiesArePreserved() {
        val coin = CoinInfoAndCoinDetail(
            CoinInfo(1, "BTC"),
            listOf(
                CoinDetail(1, 1, "100000001.01".toBigDecimal(), "0.00000001".toBigDecimal()),
                CoinDetail(2, 1, "100000001.03".toBigDecimal(), "0.00000003".toBigDecimal())
            )
        )
        assertEquals("0.00000004".toBigDecimal(), coin.getAllCount())
        assertEquals("4.0000000410".toBigDecimal(), coin.getTotalPriceSum())
        assertEquals("100000001.025".toBigDecimal(), coin.getAvg())
        assertEquals(coin.getAvg(), coin.holding()!!.average)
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
