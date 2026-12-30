package com.wonddak.coinaverage

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.wonddak.coinaverage.room.AppDatabase
import com.wonddak.coinaverage.room.CoinDetail
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class DecimalMigrationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "coin-decimal-migration-test.db"

    @After fun cleanup() {
        context.deleteDatabase(name)
    }

    private fun withRoom(block: (AppDatabase) -> Unit) {
        val room = AppDatabase.builder(context, name).build()
        try {
            block(room)
        } finally {
            room.close()
        }
    }

    private fun createLegacy(version: Int) {
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL("CREATE TABLE CoinInfo (coinId INTEGER PRIMARY KEY AUTOINCREMENT, coinName TEXT NOT NULL)")
            db.execSQL("INSERT INTO CoinInfo VALUES (5,'BTC'), (9,'ABC')")
            if (version == 2) {
                db.execSQL("ALTER TABLE CoinInfo ADD COLUMN isStock INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE CoinInfo SET isStock = 1 WHERE coinId = 9")
            }
            db.execSQL(
                """CREATE TABLE CoinDetail (
                    id INTEGER PRIMARY KEY AUTOINCREMENT, coinId INTEGER NOT NULL,
                    coinPrice REAL NOT NULL, coinCount REAL NOT NULL,
                    FOREIGN KEY(coinId) REFERENCES CoinInfo(coinId) ON DELETE CASCADE
                )"""
            )
            db.execSQL("INSERT INTO CoinDetail VALUES (3,5,?,?)", arrayOf(0.1f, 1e-8f))
            db.execSQL("INSERT INTO CoinDetail VALUES (7,5,0,0), (11,9,123456789.25,10), (50,9,1,1)")
            db.execSQL("DELETE FROM CoinDetail WHERE id = 50")
            db.version = version
        }
    }

    @Test fun migrateFromVersionOne() = verifyMigration(1)
    @Test fun migrateFromVersionTwo() = verifyMigration(2)

    @Test fun migrateEmptyDetailsWithoutReusingDeletedIds() {
        createLegacy(2)
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL("DELETE FROM CoinDetail")
        }
        withRoom { room ->
            val dao = room.dbDao()
            assertTrue(dao.getAll().all { it.coinDetailList.isEmpty() })
            dao.insertCoinDetailData(CoinDetail(null, 5))
            assertEquals(51, dao.getAll().flatMap { it.coinDetailList }.single().id)
        }
    }

    private fun verifyMigration(version: Int) {
        createLegacy(version)
        val price = "123456789012345678.012345".toBigDecimal()
        val count = "0.000000000123456789".toBigDecimal()
        withRoom { room ->
            val dao = room.dbDao()
            val coins = dao.getAll().associateBy { it.getCoinId() }
            assertEquals(setOf(5, 9), coins.keys)
            val btc = coins.getValue(5)
            assertEquals("BTC", btc.coinInfo.coinName)
            assertFalse(btc.coinInfo.isStock)
            val rows = btc.coinDetailList.associateBy { it.id }
            assertEquals(setOf(3, 7), rows.keys)
            assertEquals("0.1", rows.getValue(3).getPriceString())
            assertEquals("0.00000001".toBigDecimal(), rows.getValue(3).coinCount.stripTrailingZeros())
            assertEquals("", rows.getValue(7).getCountString())
            val stock = coins.getValue(9)
            assertEquals(version == 2, stock.coinInfo.isStock)
            assertEquals("123456789.25", stock.coinDetailList.single().getPriceString())
            val db = room.openHelper.readableDatabase
            db.query("PRAGMA index_info(index_CoinDetail_coinId)").use {
                assertTrue(it.moveToFirst())
                assertEquals("coinId", it.getString(2))
            }
            db.query("PRAGMA foreign_key_check").use { assertFalse(it.moveToFirst()) }
            dao.insertCoinDetailData(CoinDetail(null, 5))
            dao.updateCoinDetailPrice(51, price)
            dao.updateCoinDetailCount(51, count)
            dao.deleteCoinInfoById(9)
            db.query("SELECT count(*) FROM CoinDetail WHERE coinId=9").use {
                assertTrue(it.moveToFirst())
                assertEquals(0, it.getInt(0))
            }
        }
        withRoom { room ->
            val rows = room.dbDao().getAll().single().coinDetailList
            assertEquals(CoinDetail(51, 5, price, count), rows.single { it.id == 51 })
        }
    }
}
