package com.wonddak.coinaverage

import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.room.CoinInfo
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import com.wonddak.coinaverage.util.DataManager
import com.wonddak.coinaverage.util.backupJson
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class BackupPrecisionTest {
    @Test fun legacyNumbersIncludingExponentsAreAccepted() {
        val json = """{"data":[{"name":"BTC","detail":[{"price":1.0E8,"count":1.0E-8}]}]}"""
        val coin = Json.decodeFromString<DataManager.SimpleData>(json).data.single()
        assertFalse(coin.isStock)
        val detail = coin.detail.single().toEntity(5)
        assertEquals("100000000", detail.getPriceString())
        assertEquals("0.000000010", detail.getCountString())
    }

    @Test fun backupPreservesValuesBeyondDoublePrecision() {
        val row = CoinDetail(null, 5, "123456789012345678.012345".toBigDecimal(), "1.234567890123456789E-9".toBigDecimal())
        val holding = CoinInfoAndCoinDetail(CoinInfo(5, "ABC", true), listOf(row))
        val json = backupJson(listOf(holding))
        val coin = Json.decodeFromString<DataManager.SimpleData>(json).data.single()
        assertTrue(coin.isStock)
        assertEquals(row, coin.detail.single().toEntity(5))
    }
}
