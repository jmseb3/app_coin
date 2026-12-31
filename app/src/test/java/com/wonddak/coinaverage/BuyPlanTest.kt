package com.wonddak.coinaverage

import org.junit.Assert.*
import org.junit.Test
import java.math.BigDecimal

class BuyPlanTest {
    private val initial = Holding(100000.toBigDecimal(), 10.toBigDecimal())

    @Test fun budgetNeverRoundsUp() {
        val stock = budgetBuy(7000.toBigDecimal(), 500000.toBigDecimal(), true)!!
        assertEquals("71", stock.quantity.toPlainString())
        assertEquals("3000", stock.remaining.toPlainString())
        val coin = budgetBuy(3.toBigDecimal(), BigDecimal.ONE, false)!!
        assertEquals("0.33333333", coin.quantity.toPlainString())
        assertEquals("0.00000001", coin.remaining.toPlainString())
        assertNull(budgetBuy(BigDecimal.ZERO, BigDecimal.ONE, false))
        assertEquals(BigDecimal.ZERO, budgetBuy(3.toBigDecimal(), BigDecimal.ONE, true)!!.quantity)
    }

    @Test fun splitKeepsRemainderAndIncludesExistingHolding() {
        val steps = splitPlan(initial, 100000.toBigDecimal(), 9000.toBigDecimal(),
            1000.toBigDecimal(), listOf(1, 2, 3).map { it.toBigDecimal() }, true)
        assertEquals(listOf("1","4","7"), steps.map { it.buy.quantity.toPlainString() })
        assertEquals(Holding(190000.toBigDecimal(), 22.toBigDecimal()), steps.last().holding)
        assertEquals(0, steps.sumOf { it.buy.remaining }.compareTo(10000.toBigDecimal()))
        assertEquals("-13.64", steps.last().holding.averageChange(initial).toPlainString())
    }

    @Test fun rejectInvalidPricesAndWeights() {
        fun plan(gap: Int, weight: Int) = splitPlan(initial, BigDecimal.TEN, BigDecimal.ONE,
            gap.toBigDecimal(), listOf(BigDecimal.ONE, weight.toBigDecimal()), false)
        assertTrue(plan(1, 1).isEmpty())
        assertTrue(plan(0, 0).isEmpty())
        assertEquals(2, plan(0, 1).size)
    }
}
