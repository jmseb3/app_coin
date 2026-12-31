package com.wonddak.coinaverage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat

internal val CoinDetail.complete: Boolean
    get() = coinPrice.signum() > 0 && coinCount.signum() > 0

internal val CoinDetail.incomplete: Boolean
    get() = !complete && (coinPrice.signum() != 0 || coinCount.signum() != 0)

fun CoinInfoAndCoinDetail.getTotalPriceSum(): BigDecimal =
    coinDetailList.filter { it.complete }.sumOf { it.coinPrice * it.coinCount }

fun CoinInfoAndCoinDetail.getAllCount(): BigDecimal = coinDetailList.filter { it.complete }.sumOf { it.coinCount }

fun CoinInfoAndCoinDetail.getAvg(): BigDecimal {
    val count = getAllCount()
    return if (count.signum() == 0) BigDecimal.ZERO else Holding(getTotalPriceSum(), count).average
}

private val lossPercentPattern = Regex("[0-9]*[.]?[0-9]*")

internal fun String.toRecoveryRate(): BigDecimal? {
    if (!lossPercentPattern.matches(this)) return null
    val loss = toBigDecimalOrNull() ?: return null
    val remaining = 100.toBigDecimal() - loss
    if (remaining.signum() <= 0) return null

    return loss.movePointRight(2).divide(remaining, 2, RoundingMode.HALF_EVEN)
}

fun CoinInfoAndCoinDetail.getCoinId(): Int {
    return this.coinInfo.coinId!!
}

fun CoinDetail.getPriceString(): String = coinPrice.toEditString()

fun CoinDetail.getCountString(): String = coinCount.toEditString()

private fun BigDecimal.toEditString(): String = if (signum() == 0) "" else toPlainString()

fun BigDecimal.toFormat(
    dec: String,
    prefix: String = ""
): String {
    val formatter = DecimalFormat(dec)
    val formatted = formatter.format(this)
    // A rounded zero must not hide a non-zero holding.
    val value = if (signum() != 0 && formatted == formatter.format(BigDecimal.ZERO)) {
        stripTrailingZeros().toPlainString()
    } else formatted
    return value + prefix
}

fun BigDecimal.toFormat(
    format: Const.DecFormat,
    prefix: String = ""
) = this.toFormat(format.dec, prefix)


inline fun Modifier.noRippleClickable(
    crossinline onClick: () -> Unit = {},
): Modifier = composed {
    this.clickable(indication = null,
        interactionSource = remember { MutableInteractionSource() }) {
        onClick()
    }

}
