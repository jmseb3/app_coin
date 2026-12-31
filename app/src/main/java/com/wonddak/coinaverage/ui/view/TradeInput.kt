package com.wonddak.coinaverage.ui.view

import java.math.BigDecimal

private val decimalInput = Regex("[0-9]*[.]?[0-9]*")
internal fun String.tradeInput(integer: Boolean = false): BigDecimal? =
    takeIf { decimalInput.matches(it) && (!integer || '.' !in it) }?.toBigDecimalOrNull()
