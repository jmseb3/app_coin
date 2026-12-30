package com.wonddak.coinaverage.util

import android.content.Context
import android.net.Uri
import com.wonddak.coinaverage.room.AppDatabase
import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.room.CoinInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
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
                instance = DataManager(context)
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
                    val element = buildJsonObject {
                        putJsonArray("data") {
                            db.dbDao().getAll().forEach { coin ->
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
                    }
                    val stream = context.contentResolver.openOutputStream(fileUri, "wt")
                        ?: throw IOException("Unable to open backup file for writing")
                    stream.use { it.write(element.toString().toByteArray()) }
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
        val count: Float,
        val price: Float
    )

    fun import(
        fileUri: Uri,
        fail: () -> Unit = {},
        success: () -> Unit = {}
    ) {
        CoroutineScope(Dispatchers.Main).launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = context.contentResolver.openInputStream(fileUri)
                        ?: throw IOException("Unable to open backup file for reading")
                    val json = stream.bufferedReader().use { it.readText() }
                    val data = Json.decodeFromString<SimpleData>(json).data
                    val dao = db.dbDao()
                    db.runInTransaction {
                        data.forEach { info ->
                            val id = dao.insertCoinInfoData(CoinInfo(null, info.name, info.isStock)).toInt()
                            info.detail.forEach { detail ->
                                dao.insertCoinDetailData(
                                    CoinDetail(null, id, detail.price, detail.count)
                                )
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
