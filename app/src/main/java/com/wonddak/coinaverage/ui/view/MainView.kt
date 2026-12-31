package com.wonddak.coinaverage.ui.view

import androidx.compose.material3.TextButton
import com.wonddak.coinaverage.viewmodel.PurchaseChange
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.getAllCount
import com.wonddak.coinaverage.getAvg
import com.wonddak.coinaverage.getCoinId
import com.wonddak.coinaverage.getTotalPriceSum
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import com.wonddak.coinaverage.toFormat
import com.wonddak.coinaverage.ui.common.CommonText
import com.wonddak.coinaverage.ui.dialog.ConfirmDialog
import com.wonddak.coinaverage.ui.dialog.DialogButton
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2
import com.wonddak.coinaverage.viewmodel.CoinViewModel
import java.math.BigDecimal
import kotlinx.coroutines.launch

@Composable
fun MainView(
    viewModel: CoinViewModel,
    compactInput: Boolean
) {
    val nowInfo by viewModel.nowInfo.collectAsState()
    val dec by viewModel.dec.collectAsState()
    val change by viewModel.lastChange.collectAsState()
    val next by viewModel.next.collectAsState()

    nowInfo?.let { item ->
        MainContent(
            item,
            dec,
            next,
            compactInput = compactInput,
            change = change?.takeIf { it.coinId == item.getCoinId() },
            undo = viewModel::undo,
            actionAdd = {
                viewModel.addDetail(item.getCoinId())
            },
            actionResetAll = {
                viewModel.resetCoin(item.getCoinId())
            },
            actionItemReset = {
                viewModel.updateCoinDetail(item.getCoinId(), it, BigDecimal.ZERO, BigDecimal.ZERO)
            },
            actionItemDelete = {
                viewModel.deleteCoinDetail(item.getCoinId(), it)
            },
            applyAmount = { id, price, quantity -> viewModel.updateCoinDetail(item.getCoinId(), id, price, quantity) },
            actionItemUpdateCount = { id, count ->
                viewModel.updateCoinDetailCount(item.getCoinId(), id, count)
            },
            actionItemUpdatePrice = { id, price ->
                viewModel.updateCoinDetailPrice(item.getCoinId(), id, price)
            }
        )
    }
}

@Composable
private fun MainContent(
    item: CoinInfoAndCoinDetail,
    dec: String,
    next: Boolean,
    compactInput: Boolean,
    change: PurchaseChange?,
    undo: (PurchaseChange) -> Unit,
    actionAdd: () -> Unit,
    actionResetAll: () -> Unit,
    actionItemReset: (detailId: Int) -> Unit,
    actionItemDelete: (detailId: Int) -> Unit,
    applyAmount: (Int, BigDecimal, BigDecimal) -> Unit,
    actionItemUpdatePrice: (detailId: Int, price: BigDecimal) -> Unit,
    actionItemUpdateCount: (detailId: Int, count: BigDecimal) -> Unit,
) {
    val listState = rememberLazyGridState()
    var pendingRow by remember(item.getCoinId()) { mutableStateOf<Int?>(null) }
    val focus = LocalFocusManager.current
    var showTrade by rememberSaveable(item.coinInfo.coinId) { mutableStateOf(false) }
    if (showTrade) TradeSheet(item) { showTrade = false }
    var resetAll by remember(item.coinInfo.coinId) { mutableStateOf(false) }
    if (resetAll) {
        ConfirmDialog(
            message = "‘${item.coinInfo.coinName}’의 매수 기록을 모두 초기화할까요?",
            confirmText = "초기화",
            onDismissRequest = { resetAll = false },
            action = actionResetAll
        )
    }
    val scope = rememberCoroutineScope()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MATCH2)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val wide = maxWidth >= 660.dp * scale
            val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            val compact = maxHeight < (if (typing) 440.dp else 300.dp) * scale
            LaunchedEffect(item.coinDetailList.size, pendingRow) {
                val target = pendingRow ?: return@LaunchedEffect
                if (target in item.coinDetailList.indices) {
                    listState.scrollToItem(target + if (compact) 1 else 0)
                }
            }
            LaunchedEffect(compact) {
                // When the summary moves into the grid, keep its top visible after resizing.
                if (compact && !typing && listState.firstVisibleItemIndex == 1 && listState.firstVisibleItemScrollOffset == 0) {
                    listState.scrollToItem(0)
                }
            }
            Column {
                if (!compact) {
                    HoldingSummary(item, dec, wide)
                    Spacer(modifier = Modifier.height(10.dp))
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (wide) 2 else 1),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    state = listState
                ) {
                    if (compact) {
                        item(key = "summary", span = { GridItemSpan(maxLineSpan) }) {
                            HoldingSummary(item, dec, wide)
                        }
                    }
                    val list = item.coinDetailList
                    items(list.size, key = { list[it].id!! }) {
                        val detailItem = list[it]
                        val leftImeAction = if (next) ImeAction.Next else ImeAction.Done
                        val rightImeAction =
                            if (!next || it == list.size - 1) ImeAction.Done else ImeAction.Next
                        MainItemRow(
                            item = detailItem,
                            position = it + 1,
                            dec = dec,
                            leftImeAction = leftImeAction,
                            rightImeAction = rightImeAction,
                            actionReset = {
                                actionItemReset(detailItem.id!!)
                            },
                            canDelete = list.size > 1,
                            unit = if (item.coinInfo.isStock) "주" else "개",
                            focusPrice = pendingRow == it,
                            onFocusRequested = { pendingRow = null },
                            actionDelete = { actionItemDelete(detailItem.id!!) },
                            applyAmount = { price, quantity -> applyAmount(detailItem.id!!, price, quantity) },
                            updatePrice = { actionItemUpdatePrice(detailItem.id!!, it) },
                            updateCount = { actionItemUpdateCount(detailItem.id!!, it) },
                            onFocus = {
                                scope.launch {
                                    listState.scrollToItem(if (compact) it + 1 else it)
                                }
                            }
                        )
                    }
                }
            }
        }
        if (compactInput) return@Column
        if (change != null && WindowInsets.ime.getBottom(LocalDensity.current) == 0) {
            TextButton(onClick = {
                focus.clearFocus()
                pendingRow = null
                undo(change)
            }) {
                CommonText("${change.label} · 실행 취소", color = MATCH1)
            }
        }
        PurchaseActions(
            onAdd = {
                if (pendingRow == null) {
                    pendingRow = item.coinDetailList.size
                    actionAdd()
                }
            },
            onTrade = {
                focus.clearFocus()
                showTrade = true
            },
            onReset = {
                focus.clearFocus()
                resetAll = true
            }
        )
    }
}

@Composable
internal fun PurchaseActions(onAdd: () -> Unit, onTrade: () -> Unit, onReset: () -> Unit) {
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    BoxWithConstraints(Modifier.widthIn(max = 580.dp).fillMaxWidth()) {
        val columns = when {
            maxWidth >= 260.dp * scale -> 3
            maxWidth >= 158.dp * scale -> 2
            else -> 1
        }
        val actions = listOf(
            Triple("행 추가", 1f, onAdd),
            Triple("모의 계산", 1.15f, onTrade),
            Triple("전체 초기화", 1.35f, onReset)
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            actions.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (label, weight, action) ->
                        DialogButton(label, Modifier.weight(weight), onClick = action)
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldingSummary(item: CoinInfoAndCoinDetail, dec: String, wide: Boolean) {
    val metrics = listOf(
        "평균 매수 단가" to item.getAvg().toFormat(dec, " 원"),
        "총 매수 금액" to item.getTotalPriceSum().toFormat(dec, " 원"),
        "총 매수량" to item.getAllCount().toFormat(dec, if (item.coinInfo.isStock) " 주" else " 개")
    )
    val frame = Modifier.fillMaxWidth()
        .border(2.dp, MATCH1, RoundedCornerShape(12.dp))
        .padding(12.dp)
    if (wide) {
        Row(frame, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            metrics.forEach { (label, value) ->
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CommonText(label, textSize = 14f)
                    CommonText(value, textSize = 20f, color = Color.White)
                }
            }
        }
    } else {
        Column(frame, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            metrics.forEach { (label, value) -> MainInfoRow(section = label, info = value) }
        }
    }
}

@Composable
internal fun MainInfoRow(
    modifier: Modifier = Modifier,
    section: String,
    info: String,
    color: Color = MATCH1
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = if (LocalDensity.current.fontScale >= 1.5f) 1 else 2
    ) {
        CommonText(
            text = section,
            textAlign = TextAlign.Start,
            color = color
        )
        CommonText(
            text = info,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            color = color
        )
    }
}
