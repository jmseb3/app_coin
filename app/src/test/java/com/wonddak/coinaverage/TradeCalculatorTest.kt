package com.wonddak.coinaverage

import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.room.CoinInfo
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import com.wonddak.coinaverage.util.DataManager
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import com.wonddak.coinaverage.ui.view.tradeInput

class TradeCalculatorTest {
    @Test fun invalidInputsDoNotProduceResults() {
        for (input in listOf(".", "-1", "1..3", "1,000", "1e8")) assertNull(input.tradeInput())
        assertNull("1.2".tradeInput(integer = true))
        assertEquals("0.01".toBigDecimal(), ".01".tradeInput())
    }

    private val holding = Holding(1000000.toBigDecimal(), 100.toBigDecimal())

    @Test fun targetRoundsUpToTradableUnits() {
        val price = 6000.toBigDecimal()
        val target = 9000.toBigDecimal()
        assertEquals("34", holding.requiredQuantity(price, target, true).toString())
        assertEquals("33.33333334", holding.requiredQuantity(price, target, false).toString())
        assertTrue(holding.buy(price, 34.toBigDecimal()).average <= target)
        assertTrue(holding.buy(price, 33.toBigDecimal()).average > target)
    }

    @Test fun impossibleTargetsAreRejected() {
        val price = 7000.toBigDecimal()
        for (target in listOf(6000, 7000, 10000, 11000)) {
            assertNull(holding.requiredQuantity(price, target.toBigDecimal(), true))
        }
    }

    @Test fun simulationDoesNotChangeOriginal() {
        val result = holding.buy(7000.toBigDecimal(), 20.toBigDecimal())
        assertEquals(9500, result.average.intValueExact())
        assertEquals(120, result.quantity.intValueExact())
        assertEquals(100, holding.quantity.intValueExact())
    }

    @Test fun saleIncludesBothFeesAndUsesActualCost() {
        val sale = holding.sell(11000.toBigDecimal(), "0.1".toBigDecimal(), "0.2".toBigDecimal())
        assertEquals(3200, sale.fees.intValueExact())
        assertEquals(1097800, sale.netProceeds.intValueExact())
        assertEquals(96800, sale.profit.intValueExact())
        assertEquals("9.67", sale.returnRate.toPlainString())
    }

    @Test fun emptyRowsAreIgnoredButPartialTradesBlockSimulation() {
        val empty = CoinDetail(1, 1)
        val coin = CoinInfoAndCoinDetail(CoinInfo(1, "BTC"), listOf(empty, CoinDetail(2, 1, 100.toBigDecimal(), "0.01".toBigDecimal())))
        assertEquals(1, coin.holding()!!.cost.intValueExact())
        assertNull(coin.copy(coinDetailList = listOf(empty)).holding())
        assertNull(coin.copy(coinDetailList = coin.coinDetailList + empty.copy(coinCount = 1.toBigDecimal())).holding())
    }

    @Test fun backupsWithoutAssetTypeRemainCompatible() {
        val data = Json.decodeFromString<DataManager.SimpleData>(
            """{"data":[{"name":"BTC","detail":[]},{"name":"ABC","detail":[],"isStock":true}]}"""
        )
        assertFalse(data.data.first().isStock)
        assertTrue(data.data.last().isStock)
    }
}
