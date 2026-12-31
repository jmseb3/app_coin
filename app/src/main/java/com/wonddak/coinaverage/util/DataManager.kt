package com.wonddak.coinaverage.util

import android.content.Context
import android.net.Uri
import com.wonddak.coinaverage.room.AppDatabase
import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.room.CoinInfo
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.io.IOException


class DataManager(
    val context: Context
) {

    companion object {
        private var instance: DataManager? = null
        fun getInstance(context: Context): DataManager {
            if (instance == null) {
                instance = DataManager(context.applicationContext)
            }
            return instance!!
        }
    }

    private val db = AppDatabase.getInstance(context)

    fun export(
        fileUri: Uri,
        fail: () -> Unit = {},
        success: () -> Unit = {}
    ) {
        CoroutineScope(Dispatchers.Main).launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = backupJson(db.dbDao().getAll())
                    val stream = context.contentResolver.openOutputStream(fileUri, "wt")
                        ?: throw IOException("Unable to open backup file for writing")
                    stream.use { it.write(json.toByteArray()) }
                }
            }
            result.onSuccess {
                success()
            }.onFailure {
                fail()
            }
        }
    }

    @Serializable
    data class SimpleData(
        @SerialName("data")
        val `data`: List<SimpleInfo>
    )

    @Serializable
    data class SimpleInfo(
        val name: String,
        val detail: List<SimpleDetail>,
        val isStock: Boolean = false
    )

    @Serializable
    data class SimpleDetail(
        val count: JsonPrimitive,
        val price: JsonPrimitive
    ) {
        fun toEntity(coinId: Int) = CoinDetail(
            null, coinId, price.content.toBigDecimal(), count.content.toBigDecimal()
        )
    }

    internal suspend fun preview(uri: Uri): SimpleData = withContext(Dispatchers.IO) {
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to open backup")
        parseBackup(stream.bufferedReader().use { it.readText() })
    }

    internal fun import(
        backup: SimpleData,
        fail: () -> Unit,
        success: () -> Unit
    ) {
        CoroutineScope(Dispatchers.Main).launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val dao = db.dbDao()
                    db.runInTransaction {
                        backup.data.forEach { info ->
                            val id = dao.insertCoinInfoData(CoinInfo(null, info.name, info.isStock)).toInt()
                            info.detail.forEach { detail ->
                                dao.insertCoinDetailData(detail.toEntity(id))
                            }
                        }
                    }
                }
            }
            result.onSuccess {
                success()
            }.onFailure {
                fail()
            }
        }
    }

}

internal fun parseBackup(json: String): DataManager.SimpleData {
    val backup = Json.decodeFromString<DataManager.SimpleData>(json)
    require(backup.data.isNotEmpty())
    backup.data.forEach { coin ->
        require(coin.name.isNotBlank())
        coin.detail.forEach { detail ->
            val value = detail.toEntity(0)
            require(value.coinPrice.signum() >= 0 && value.coinCount.signum() >= 0)
        }
    }
    return backup
}

internal fun DataManager.SimpleData.duplicateCount(existing: List<String>): Int {
    val names = existing.mapTo(mutableSetOf()) { it.trim() }
    return data.count { !names.add(it.name.trim()) }
}

internal fun backupJson(coins: List<CoinInfoAndCoinDetail>) = buildJsonObject {
    putJsonArray("data") {
        coins.forEach { coin ->
            addJsonObject {
                put("name", coin.coinInfo.coinName)
                if (coin.coinInfo.isStock) put("isStock", true)
                putJsonArray("detail") {
                    coin.coinDetailList.forEach { detail ->
                        addJsonObject {
                            put("count", detail.coinCount)
                            put("price", detail.coinPrice)
                        }
                    }
                }
            }
        }
    }
}.toString()
