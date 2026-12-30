package com.wonddak.coinaverage.room

import androidx.room.*
import java.math.BigDecimal

@Entity
data class CoinInfo(
    @PrimaryKey(autoGenerate = true) var coinId: Int?,
    var coinName: String,
    @ColumnInfo(defaultValue = "0") val isStock: Boolean = false,
)

@Entity(
    indices = [Index("coinId")],
    foreignKeys = [
        ForeignKey(
            entity = CoinInfo::class,
            parentColumns = arrayOf("coinId"),
            childColumns = arrayOf("coinId"),
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CoinDetail(
    @PrimaryKey(autoGenerate = true) val id: Int?,
    val coinId: Int,
    var coinPrice: BigDecimal = BigDecimal.ZERO,
    var coinCount: BigDecimal = BigDecimal.ZERO
)

data class CoinInfoAndCoinDetail(
    @Embedded val coinInfo: CoinInfo,

    @Relation(
        parentColumn = "coinId",
        entityColumn = "coinId"
    )

    val coinDetailList: List<CoinDetail>
)