package com.wonddak.coinaverage.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [CoinInfo::class, CoinDetail::class],
    version = 3,
    exportSchema = true
)
@TypeConverters(DecimalConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dbDao(): dbDao

    companion object {
        private var INSTANCE: AppDatabase? = null

        internal fun builder(context: Context, name: String) =
            Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(migration1To2, migration2To3)

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                builder(context, "coindb")
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).dbDao().insertCoinInfoData(CoinInfo(1,"메인코인"))
                                getInstance(context).dbDao().insertCoinDetailData(CoinDetail(null,1))
                                getInstance(context).dbDao().insertCoinDetailData(CoinDetail(null,1))
                            }
                        }

                    })
                    .build()
            }.also {
                INSTANCE = it
            }
        }
    }
}