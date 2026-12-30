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

fun CoinInfoAndCoinDetail.getTotalPriceSum(): Float {
    return this.coinDetailList.fold(0f) { acc, coinDetail ->
        acc + coinDetail.coinPrice * coinDetail.coinCount
    }
}

fun CoinInfoAndCoinDetail.getAllCount(): Float {
    return this.coinDetailList.fold(0f) { acc, coinDetail ->
        acc + coinDetail.coinCount
    }
}

fun CoinInfoAndCoinDetail.getAvg(): Float {
    val totalCount = coinDetailList.sumOf { it.coinCount.toDouble() }
    if (totalCount == 0.0) return 0f

    val totalPrice = coinDetailList.sumOf { it.coinPrice.toDouble() * it.coinCount }
    return (totalPrice / totalCount).toFloat()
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

fun CoinDetail.getTotalPrice(): Float {
    return this.coinPrice * this.coinCount
}

fun CoinDetail.getPriceString(): String = coinPrice.toEditString()

fun CoinDetail.getCountString(): String = coinCount.toEditString()

private fun Float.toEditString(): String =
    if (this == 0f || !isFinite()) "" else toBigDecimal().toPlainString()

fun Float.toFormat(
    dec: String,
    prefix: String = ""
): String {
    return DecimalFormat(dec).format(this) + prefix
}

fun Float.toFormat(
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
