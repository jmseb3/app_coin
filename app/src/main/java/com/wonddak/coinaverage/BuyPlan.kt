package com.wonddak.coinaverage

import java.math.BigDecimal
import java.math.RoundingMode

internal data class BudgetBuy(val price: BigDecimal, val budget: BigDecimal, val quantity: BigDecimal) {
    val spent = quantity * price
    val remaining = budget - spent
}

internal fun budgetBuy(price: BigDecimal, budget: BigDecimal, stock: Boolean): BudgetBuy? {
    if (price.signum() <= 0 || budget.signum() <= 0) return null
    return BudgetBuy(price, budget, budget.divide(price, if (stock) 0 else 8, RoundingMode.DOWN))
}

internal data class BuyStep(val buy: BudgetBuy, val holding: Holding) {
    fun averageChange(initial: Holding): BigDecimal =
        (holding.average - initial.average).movePointRight(2)
            .divide(initial.average, 2, RoundingMode.HALF_UP)
}

internal fun splitPlan(
    initial: Holding, total: BigDecimal, first: BigDecimal, gap: BigDecimal,
    weights: List<BigDecimal>, stock: Boolean
): List<BuyStep> {
    if (total.signum() <= 0 || gap.signum() < 0 || weights.any { it.signum() <= 0 } ||
        first <= gap * weights.lastIndex.toBigDecimal()) return emptyList()

    val sum = weights.sumOf { it }
    var weight = BigDecimal.ZERO
    var allocated = BigDecimal.ZERO
    var holding = initial
    return weights.mapIndexed { index, part ->
        weight += part
        // Round cumulative allocations so the last step receives any rounding remainder.
        val end = (total * weight).divide(sum, maxOf(8, total.scale()), RoundingMode.DOWN)
        val buy = budgetBuy(first - gap * index.toBigDecimal(), end - allocated, stock)
            ?: return emptyList()
        allocated = end
        holding = holding.buy(buy.price, buy.quantity)
        BuyStep(buy, holding)
    }
}
