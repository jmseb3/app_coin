package com.wonddak.coinaverage.room

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

internal val migration1To2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE CoinInfo ADD COLUMN isStock INTEGER NOT NULL DEFAULT 0")
    }
}

internal val migration2To3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE CoinDetail_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                coinId INTEGER NOT NULL,
                coinPrice TEXT NOT NULL,
                coinCount TEXT NOT NULL,
                FOREIGN KEY(coinId) REFERENCES CoinInfo(coinId) ON DELETE CASCADE
            )"""
        )
        db.compileStatement(
            "INSERT INTO CoinDetail_new (id, coinId, coinPrice, coinCount) VALUES (?, ?, ?, ?)"
        ).use { insert ->
            db.query("SELECT id, coinId, coinPrice, coinCount FROM CoinDetail").use { rows ->
                while (rows.moveToNext()) {
                    insert.bindLong(1, rows.getLong(0))
                    insert.bindLong(2, rows.getLong(1))
                    insert.bindString(3, legacyDecimal(rows.getDouble(2)))
                    insert.bindString(4, legacyDecimal(rows.getDouble(3)))
                    insert.executeInsert()
                }
            }
        }

        // Keep the high-water mark even if the most recently inserted rows were deleted.
        db.execSQL("DELETE FROM sqlite_sequence WHERE name = 'CoinDetail_new'")
        db.execSQL(
            """INSERT INTO sqlite_sequence(name, seq)
                SELECT 'CoinDetail_new', seq FROM sqlite_sequence WHERE name = 'CoinDetail'"""
        )
        db.execSQL("DROP TABLE CoinDetail")
        db.execSQL("ALTER TABLE CoinDetail_new RENAME TO CoinDetail")
        db.execSQL("CREATE INDEX index_CoinDetail_coinId ON CoinDetail(coinId)")
    }
}

// Room widened Float to SQLite REAL. Recover its decimal spelling without exposing binary noise.
private fun legacyDecimal(value: Double): String {
    val original = value.toFloat()
    val decimal = if (original.toDouble() == value) original.toBigDecimal() else value.toBigDecimal()
    return decimal.toPlainString()
}
