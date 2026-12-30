package com.wonddak.coinaverage.ui.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.launch

@Composable
fun MainView(
    viewModel: CoinViewModel,
    updateTitle :(name:String) -> Unit
) {
    val nowInfo by viewModel.nowInfo.collectAsState()
    val dec by viewModel.dec.collectAsState()
    val next by viewModel.next.collectAsState()

    androidx.compose.runtime.LaunchedEffect(nowInfo) {
        nowInfo?.coinInfo?.coinName?.let { updateTitle(it) }
    }
    nowInfo?.let { item ->
        MainContent(
            item,
            dec,
            next,
            actionAdd = {
                viewModel.addDetail(item.getCoinId())
            },
            actionResetAll = {
                viewModel.resetCoin(item.getCoinId())
            },
            actionItemReset = {
                viewModel.resetCoinDetail(it)
            },
            actionItemDelete = {
                viewModel.deleteCoinDetail(it)
            },
            actionItemUpdateCount = { id, count ->
                viewModel.updateCoinDetailCount(id, count)
            },
            actionItemUpdatePrice = { id, price ->
                viewModel.updateCoinDetailPrice(id, price)
            }
        )
    }
}

@Composable
private fun MainContent(
    item: CoinInfoAndCoinDetail,
    dec: String,
    next: Boolean,
    actionAdd: () -> Unit,
    actionResetAll: () -> Unit,
    actionItemReset: (detailId: Int) -> Unit,
    actionItemDelete: (detailId: Int) -> Unit,
    actionItemUpdatePrice: (detailId: Int, price: Float) -> Unit,
    actionItemUpdateCount: (detailId: Int, count: Float) -> Unit,
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val focus = LocalFocusManager.current
    var showTrade by remember(item.coinInfo.coinId) { mutableStateOf(false) }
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
        modifier = Modifier
            .fillMaxSize()
            .background(MATCH2)
            .padding(10.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .border(
                        width = 2.dp,
                        color = MATCH1,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MainInfoRow(
                    section = "평균 매수 단가 :",
                    info = item.getAvg().toFormat(dec, " 원")
                )
                MainInfoRow(
                    section = "총 매수 금액 :",
                    info = item.getTotalPriceSum().toFormat(dec, " 원")
                )
                MainInfoRow(
                    section = "총 매수량 :",
                    info = item.getAllCount().toFormat(dec, if (item.coinInfo.isStock) " 주" else " 개")
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                state = listState
            ) {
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
                        actionDelete = {
                            if (list.size > 1) {
                                actionItemDelete(detailItem.id!!)
                            } else {
                                Toast.makeText(context, "최소 하나는 존재해야합니다.", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        },
                        updatePrice = { price ->
                            price.ifEmpty { "0" }.toFloatOrNull()?.takeIf { it.isFinite() }?.let {
                                actionItemUpdatePrice(detailItem.id!!, it)
                            }
                        },
                        updateCount = { count ->
                            count.ifEmpty { "0" }.toFloatOrNull()?.takeIf { it.isFinite() }?.let {
                                actionItemUpdateCount(detailItem.id!!, it)
                            }
                        },
                        onFocus = {
                            scope.launch {
                                listState.scrollToItem(it)
                            }
                        }
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MATCH2),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DialogButton(
                text = "행 추가",
                modifier = Modifier.weight(1f)
            ) {
                actionAdd()
            }
            DialogButton(
                text = "모의 계산",
                modifier = Modifier.weight(1.25f)
            ) {
                focus.clearFocus()
                showTrade = true
            }
            DialogButton(
                text = "전체 초기화",
                modifier = Modifier.weight(1f)
            ) {
                focus.clearFocus()
                resetAll = true
            }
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
    Row(modifier = modifier) {
        CommonText(
            text = section,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Left,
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
