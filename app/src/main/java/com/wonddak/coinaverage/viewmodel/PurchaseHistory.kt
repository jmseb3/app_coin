package com.wonddak.coinaverage.viewmodel

import com.wonddak.coinaverage.room.AppDatabase
import com.wonddak.coinaverage.room.CoinDetail
import kotlinx.coroutines.flow.MutableStateFlow

internal data class PurchaseChange(
    val coinId: Int,
    val rowId: Int?,
    val label: String,
    val before: List<CoinDetail>,
    val after: List<CoinDetail>
)

// Called only on the view model's serial write dispatcher.
internal class PurchaseHistory(private val db: AppDatabase) {
    private val dao = db.dbDao()
    val last = MutableStateFlow<PurchaseChange?>(null)

    fun record(coinId: Int, label: String, rowId: Int? = null, typing: Boolean = false, write: () -> Unit) {
        last.value = db.runInTransaction<PurchaseChange?> {
            val current = dao.purchaseRows(coinId, rowId)
            val previous = last.value
            val continued = typing && previous != null && previous.coinId == coinId &&
                previous.rowId == rowId && previous.label == label && previous.after == current
            val before = if (continued) previous.before else current
            write()
            val after = dao.purchaseRows(coinId, rowId)
            if (before == after) null else PurchaseChange(coinId, rowId, label, before, after)
        }
    }

    fun undo(change: PurchaseChange) {
        if (last.value != change) return
        db.runInTransaction {
            // A backup restore or a newer write must never be overwritten.
            if (dao.purchaseRows(change.coinId, change.rowId) != change.after) return@runInTransaction
            if (change.rowId == null) dao.clearCoinDetail(change.coinId)
            else dao.deleteCoinDetailById(change.rowId)
            dao.restoreRows(change.before)
        }
        last.value = null
    }
}
