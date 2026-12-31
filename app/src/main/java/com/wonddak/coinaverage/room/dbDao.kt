package com.wonddak.coinaverage.room

import androidx.room.*
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow

@Dao
interface dbDao {

    @Transaction
    @Query("SELECT * FROM CoinInfo")
    fun getAllFlow(): Flow<List<CoinInfoAndCoinDetail>>

    @Transaction
    @Query("SELECT * FROM CoinInfo")
    fun getAll(): List<CoinInfoAndCoinDetail>

    @Query("SELECT * FROM CoinDetail WHERE coinId = :coinId AND (:rowId IS NULL OR id = :rowId) ORDER BY id")
    fun purchaseRows(coinId: Int, rowId: Int?): List<CoinDetail>

    @Insert
    fun restoreRows(rows: List<CoinDetail>)

    // 코인정보 관련
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCoinInfoData(coinInfo: CoinInfo): Long

    @Query("UPDATE CoinInfo SET coinName=:coinName, isStock=:isStock WHERE coinId=:coinId")
    fun updateCoinInfo(coinId: Int, coinName: String, isStock: Boolean)

    @Query("DELETE FROM CoinInfo WHERE coinId =:id")
    fun deleteCoinInfoById(id: Int)

//    코인디테일관련련

    @Query("DELETE FROM CoinDetail WHERE id =:id")
    fun deleteCoinDetailById(id: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCoinDetailData(coinDetail: CoinDetail)

    @Query("UPDATE CoinDetail SET coinPrice= :coinPrice,coinCount= :coinCount  WHERE id=:id")
    fun updateCoinDetail(id: Int, coinPrice: BigDecimal, coinCount: BigDecimal)

    @Query("UPDATE CoinDetail SET coinCount= :coinCount  WHERE id=:id")
    fun updateCoinDetailCount(id: Int, coinCount: BigDecimal)

    @Query("UPDATE CoinDetail SET coinPrice= :coinPrice  WHERE id=:id")
    fun updateCoinDetailPrice(id: Int, coinPrice: BigDecimal)

    @Query("DELETE From CoinDetail WHERE coinId=:coinId")
    fun clearCoinDetail(coinId: Int)
}