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

    private val history = PurchaseHistory(db)
    internal val lastChange: StateFlow<PurchaseChange?> = history.last

    internal fun undo(change: PurchaseChange) {
        viewModelScope.launch(writes) { history.undo(change) }
    }

    fun addDetail(coinId: Int) {
        viewModelScope.launch(writes) {
            history.record(coinId, "행 추가") {
                db.dbDao().insertCoinDetailData(CoinDetail(null, coinId))
            }
        }
    }

    fun resetCoin(coinId: Int) {
        viewModelScope.launch(writes) {
            history.record(coinId, "전체 초기화") {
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

    fun updateCoinDetailPrice(coinId: Int, id: Int, price: BigDecimal) {
        viewModelScope.launch(writes) {
            history.record(coinId, "매수가 변경", id, typing = true) {
                db.dbDao().updateCoinDetailPrice(id, price)
            }
        }
    }

    fun updateCoinDetailCount(coinId: Int, id: Int, count: BigDecimal) {
        viewModelScope.launch(writes) {
            history.record(coinId, "매수량 변경", id, typing = true) {
                db.dbDao().updateCoinDetailCount(id, count)
            }
        }
    }

    fun updateCoinDetail(coinId: Int, id: Int, price: BigDecimal, count: BigDecimal) {
        viewModelScope.launch(writes) {
            history.record(coinId, if (price.signum() == 0) "입력값 초기화" else "금액 입력", id) {
                db.dbDao().updateCoinDetail(id, price, count)
            }
        }
    }

    fun deleteCoinDetail(coinId: Int, id: Int) {
        viewModelScope.launch(writes) {
            history.record(coinId, "행 삭제") {
                db.dbDao().deleteCoinDetailById(id)
            }
        }
    }

    var showUpdateNeed by mutableStateOf(false)
}
