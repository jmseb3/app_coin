package com.wonddak.coinaverage

import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import java.math.BigDecimal
import java.math.RoundingMode

internal data class Holding(val cost: BigDecimal, val quantity: BigDecimal) {
    val average: BigDecimal get() = cost.divide(quantity, 12, RoundingMode.HALF_UP)

    fun buy(price: BigDecimal, amount: BigDecimal) =
        Holding(cost + price * amount, quantity + amount)

    fun requiredQuantity(price: BigDecimal, target: BigDecimal, stock: Boolean): BigDecimal? {
        val gap = cost - quantity * target
        if (price.signum() <= 0 || price >= target || gap.signum() <= 0) return null
        return gap.divide(target - price, if (stock) 0 else 8, RoundingMode.CEILING)
    }

    fun sell(price: BigDecimal, buyFee: BigDecimal, sellFee: BigDecimal): Sale {
        val proceeds = price * quantity
        val entryFee = (cost * buyFee).movePointLeft(2)
        val exitFee = (proceeds * sellFee).movePointLeft(2)
        val invested = cost + entryFee
        val profit = proceeds - exitFee - invested
        return Sale(
            entryFee + exitFee, proceeds - exitFee, profit,
            profit.movePointRight(2).divide(invested, 2, RoundingMode.HALF_UP)
        )
    }
}

internal data class Sale(
    val fees: BigDecimal,
    val netProceeds: BigDecimal,
    val profit: BigDecimal,
    val returnRate: BigDecimal
)

internal fun CoinInfoAndCoinDetail.holding(): Holding? {
    var cost = BigDecimal.ZERO
    var quantity = BigDecimal.ZERO
    for (row in coinDetailList) {
        if (row.coinPrice == 0f && row.coinCount == 0f) continue
        if (!row.coinPrice.isFinite() || !row.coinCount.isFinite() ||
            row.coinPrice <= 0 || row.coinCount <= 0) return null
        val count = row.coinCount.toBigDecimal()
        cost += row.coinPrice.toBigDecimal() * count
        quantity += count
    }
    return if (quantity.signum() > 0) Holding(cost, quantity) else null
}
