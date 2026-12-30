package com.wonddak.coinaverage.room

import androidx.room.TypeConverter
import java.math.BigDecimal

class DecimalConverter {
    @TypeConverter
    fun encode(value: BigDecimal): String = value.toPlainString()

    @TypeConverter
    fun decode(value: String): BigDecimal = value.toBigDecimal()
}
