package com.wonddak.coinaverage.ui

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.wonddak.coinaverage.room.*
import com.wonddak.coinaverage.viewmodel.PurchaseHistory
import org.junit.Assert.*
import org.junit.Test

class PurchaseHistoryTest {
    @Test fun restoresOnlyLatestOperationAndPreservesOtherHoldings() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.dbDao()
            val history = PurchaseHistory(db)
            val rows = (1..3).map {
                CoinDetail(it, if (it == 3) 2 else 1, "123456.00000001".toBigDecimal(), it.toBigDecimal())
            }
            dao.insertCoinInfoData(CoinInfo(1, "A"))
            dao.insertCoinInfoData(CoinInfo(2, "B"))
            dao.restoreRows(rows)
            fun checkOriginal() {
                assertEquals(rows.take(2), dao.purchaseRows(1, null))
                assertEquals(rows.takeLast(1), dao.purchaseRows(2, null))
                assertNull(history.last.value)
            }
            for (price in listOf(1, 12, 123)) {
                history.record(1, "매수가 변경", 1, typing = true) {
                    dao.updateCoinDetailPrice(1, price.toBigDecimal())
                }
            }
            history.undo(history.last.value!!)
            checkOriginal()
            history.record(1, "행 삭제") { dao.deleteCoinDetailById(1) }
            history.undo(history.last.value!!)
            checkOriginal()
            history.record(1, "전체 초기화") {
                dao.clearCoinDetail(1)
                repeat(2) { dao.insertCoinDetailData(CoinDetail(null, 1)) }
            }
            history.undo(history.last.value!!)
            checkOriginal()
            history.record(1, "금액 입력", 1) { dao.updateCoinDetail(1, 2.toBigDecimal(), 3.toBigDecimal()) }
            dao.updateCoinDetailCount(1, 9.toBigDecimal())
            history.undo(history.last.value!!)
            assertEquals(9.toBigDecimal(), dao.purchaseRows(1, 1).single().coinCount)
        } finally {
            db.close()
        }
    }
}
