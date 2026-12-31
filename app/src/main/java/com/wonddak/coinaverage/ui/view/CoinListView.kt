package com.wonddak.coinaverage.ui.view

import com.wonddak.coinaverage.complete
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.Const
import com.wonddak.coinaverage.R
import com.wonddak.coinaverage.getAllCount
import com.wonddak.coinaverage.getCoinId
import com.wonddak.coinaverage.getTotalPriceSum
import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.room.CoinInfo
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import com.wonddak.coinaverage.toFormat
import com.wonddak.coinaverage.ui.common.CommonText
import com.wonddak.coinaverage.ui.dialog.ConfirmDialog
import com.wonddak.coinaverage.ui.dialog.NameDialog
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2
import com.wonddak.coinaverage.viewmodel.CoinViewModel

@Composable
fun CoinListView(
    viewModel: CoinViewModel,
    activeId: Int? = null,
    moveToMain: () -> Unit
) {
    val dec by viewModel.dec.collectAsState()
    val totalCoinList by viewModel.totalCoinList.collectAsState()
    val selected by viewModel.nowInfo.collectAsState()
    val names = remember(totalCoinList) { totalCoinList.groupingBy { it.coinInfo.coinName }.eachCount() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MATCH2)
            .padding(10.dp)
    ) {
        CommonText(
            text = if (activeId != null) "내 종목" else "종목을 선택하면 매수 기록이 열립니다.",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(330.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(totalCoinList.size, key = { totalCoinList[it].getCoinId() }) {
                val item = totalCoinList[it]
                CoinListItem(
                    item = item,
                    dec = dec,
                    active = selected?.coinInfo?.coinId == item.getCoinId(),
                    duplicate = names.getValue(item.coinInfo.coinName) > 1,
                    clickItem = {
                        viewModel.setId(item.getCoinId())
                        moveToMain()
                    },
                    clickLongItem = { name, isStock ->
                        viewModel.updateCoin(item.getCoinId(), name, isStock)
                    },
                    canDelete = totalCoinList.size > 1,
                    deleteItem = {
                        viewModel.deleteCoin(item.getCoinId())
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CoinListItem(
    item: CoinInfoAndCoinDetail,
    dec: String,
    clickItem: () -> Unit,
    clickLongItem: (name: String, isStock: Boolean) -> Unit,
    canDelete: Boolean,
    deleteItem: () -> Unit,
    duplicate: Boolean = false,
    active: Boolean = false
) {
    val name = item.coinInfo.coinName + if (duplicate) " (#${item.coinInfo.coinId})" else ""
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }
    var showNameEditDialog by rememberSaveable {
        mutableStateOf(false)
    }
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (active) Color.White else MATCH1
        ),
        modifier = Modifier.combinedClickable(
            onClick = {
                clickItem()
            },
            onLongClick = {
                showNameEditDialog = true
            }
        )
    ) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CommonText(
                    text = (if (active) "선택됨 · " else "") + (if (item.coinInfo.isStock) "주식 · " else "코인 · ") + name,
                    modifier = Modifier.weight(1f),
                    color = MATCH2
                )
                TextButton(onClick = { showNameEditDialog = true }) {
                    CommonText("수정", color = MATCH2)
                }
                IconButton(enabled = canDelete, onClick = { showDeleteDialog = true }) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_delete_24),
                        contentDescription = "$name 삭제",
                        tint = if (canDelete) MATCH2 else MATCH2.copy(alpha = 0.38f)
                    )
                }
            }
            if (!canDelete) CommonText("종목은 하나 이상 필요합니다.", color = MATCH2, textSize = 13f)
            MainInfoRow(section = "총 매수 금액", info = item.getTotalPriceSum().toFormat(dec, "원"), color = MATCH2)
            MainInfoRow(
                section = "총 매수량",
                info = item.getAllCount().toFormat(dec, if (item.coinInfo.isStock) "주" else "개"),
                color = MATCH2
            )
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            message = "‘$name’ 종목을 삭제할까요?",
            description = "완료된 매수 ${item.coinDetailList.count { it.complete }}건 · 총 ${item.getTotalPriceSum().toFormat(dec, "원")}\n모든 입력 기록이 함께 삭제됩니다.",
            confirmText = "삭제",
            onDismissRequest = { showDeleteDialog = false }
        ) {
            deleteItem()
        }
    }

    if (showNameEditDialog) {
        NameDialog(
            coinInfoAndCoinDetail = item,
            onDismissRequest = { showNameEditDialog = false }
        ) { name, isStock ->
            clickLongItem(name, isStock)
        }
    }

}

@Composable
@Preview
private fun ItemPreview() {
    CoinListItem(
        item = CoinInfoAndCoinDetail(
            CoinInfo(null, "메인코인"),
            listOf(CoinDetail(null, 1, "0.5".toBigDecimal(), "2.5".toBigDecimal()))
        ),
        dec = Const.DecFormat.Two.dec,
        {}, { _, _ -> }, true, {}
    )
}