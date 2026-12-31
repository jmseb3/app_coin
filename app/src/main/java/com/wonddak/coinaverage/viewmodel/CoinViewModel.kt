package com.wonddak.coinaverage.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wonddak.coinaverage.Const
import com.wonddak.coinaverage.room.AppDatabase
import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.room.CoinInfo
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import com.wonddak.coinaverage.util.Config
import java.math.BigDecimal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CoinViewModel(
    private val db: AppDatabase,
    private val config: Config
) : ViewModel() {

    // Keep edits and resets in input order even when Room is busy.
    private val writes = Dispatchers.IO.limitedParallelism(1)
    private var _totalCoinList: MutableStateFlow<List<CoinInfoAndCoinDetail>> = MutableStateFlow(
        emptyList()
    )

    val totalCoinList: StateFlow<List<CoinInfoAndCoinDetail>>
        get() = _totalCoinList

    val id = config.getIdData().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = -1
    )

    val next = config.getNext().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = false
    )

    val dec = config.getDec().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = Const.DecFormat.Two.dec
    )
    val reward = config.getReward().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = 0L
    )

    val nowInfo: StateFlow<CoinInfoAndCoinDetail?> = totalCoinList.combine(id) { list, id ->
        list.find { it.coinInfo.coinId == id } ?: list.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(),
        initialValue = null
    )

    init {
        viewModelScope.launch {
            db.dbDao().getAllFlow().collect {
                _totalCoinList.value = it
            }
        }
        viewModelScope.launch {
            reward.collect {
                Log.d("JWH", "get reward : $it")
            }
        }
    }

    fun setId(id: Int) {
        viewModelScope.launch {
            config.setId(id)
        }
    }

    fun setDec(dec: String) {
        viewModelScope.launch {
            config.setDec(dec)
        }
    }

    fun setNext(next: Boolean) {
        viewModelScope.launch {
            config.setNext(next)
        }
    }

    fun setReward(time:Long) {
        viewModelScope.launch {
            config.setReward(time)
        }
    }

    fun insertCoin(name: String, isStock: Boolean) {
        viewModelScope.launch(writes) {
            val id = db.runInTransaction<Int> {
                val coinId = db.dbDao().insertCoinInfoData(CoinInfo(null, name, isStock)).toInt()
                insertEmptyDetails(coinId)
                coinId
            }
            setId(id)
        }
    }

    fun updateCoin(coinId: Int, name: String, isStock: Boolean) {
        viewModelScope.launch(writes) {
            db.dbDao().updateCoinInfo(coinId, name, isStock)
        }
    }

    fun deleteCoin(coinId: Int) {
        viewModelScope.launch(writes) {
            db.dbDao().deleteCoinInfoById(coinId)
        }
    }

    fun addDetail(coinId: Int) {
        viewModelScope.launch(writes) {
            db.dbDao().insertCoinDetailData(CoinDetail(null, coinId))
        }
    }

    fun resetCoin(coinId: Int) {
        viewModelScope.launch(writes) {
            db.runInTransaction {
                db.dbDao().clearCoinDetail(coinId)
                insertEmptyDetails(coinId)
            }
        }
    }

    private fun insertEmptyDetails(coinId: Int) {
        repeat(2) {
            db.dbDao().insertCoinDetailData(CoinDetail(null, coinId))
        }
    }

    fun updateCoinDetailPrice(
        coinDetailId: Int,
        coinPrice: BigDecimal,
    ) {
        viewModelScope.launch(writes) {
            db.dbDao()
                .updateCoinDetailPrice(coinDetailId, coinPrice)
        }
    }

    fun updateCoinDetailCount(
        coinDetailId: Int,
        coinCount: BigDecimal,
    ) {
        viewModelScope.launch(writes) {
            db.dbDao()
                .updateCoinDetailCount(coinDetailId, coinCount)
        }
    }

    fun updateCoinDetail(
        coinDetailId: Int,
        coinPrice: BigDecimal,
        coinCount: BigDecimal
    ) {
        viewModelScope.launch(writes) {
            db.dbDao()
                .updateCoinDetail(coinDetailId, coinPrice, coinCount)
        }
    }

    fun resetCoinDetail(
        coinDetailId: Int,
    ) = updateCoinDetail(coinDetailId, BigDecimal.ZERO, BigDecimal.ZERO)

    fun deleteCoinDetail(
        coinDetailId: Int
    ) {
        viewModelScope.launch(writes) {
            db.dbDao().deleteCoinDetailById(coinDetailId)
        }
    }

    var showUpdateNeed by mutableStateOf(false)
}
