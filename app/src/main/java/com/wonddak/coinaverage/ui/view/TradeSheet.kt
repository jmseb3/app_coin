package com.wonddak.coinaverage.ui.view

import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.wonddak.coinaverage.incomplete
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.Holding
import com.wonddak.coinaverage.holding
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TradeSheet(item: CoinInfoAndCoinDetail, close: () -> Unit) {
    val stock = item.coinInfo.isStock
    val unit = if (stock) "주" else "개"
    val holding = remember(item) { item.holding() }
    val plans = rememberSaveableStateHolder()
    var planning by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var price by rememberSaveable { mutableStateOf("") }
    var target by rememberSaveable { mutableStateOf("") }
    var count by rememberSaveable { mutableStateOf("") }
    var sell by rememberSaveable { mutableStateOf("") }
    var buyFee by rememberSaveable { mutableStateOf("") }
    var sellFee by rememberSaveable { mutableStateOf("") }

    TradeContainer(close) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp).padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(item.coinInfo.coinName, style = MaterialTheme.typography.titleLarge)
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("기본 계산", "매수 계획").forEachIndexed { i, label ->
                    val selected = planning == (i == 1)
                    FilterChip(selected, onClick = {
                        if (!selected) {
                            planning = !planning
                            tab = 0
                        }
                    }, label = { Text(label) })
                }
            }
            val incomplete = item.coinDetailList.indexOfFirst { it.incomplete }
            if (holding == null && (!planning || incomplete >= 0)) {
                Text(if (incomplete >= 0) "${incomplete + 1}차 매수는 합계에서 제외됐어요. 두 칸을 모두 채우거나 비운 뒤 다시 계산해 주세요."
                    else "매수가와 매수량을 모두 입력해 주세요.")
                TextButton(onClick = close) { Text("매수 기록으로 돌아가기") }
                return@Column
            }
            if (holding != null) FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("현재 평단 ${holding.average.fmt()}원")
                Text("보유 ${holding.quantity.fmt()}$unit")
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val shortLabels = maxWidth < 252.dp * LocalDensity.current.fontScale
                PrimaryTabRow(selectedTabIndex = tab, containerColor = MATCH1, contentColor = MATCH2) {
                    val titles = if (planning) listOf("예산 역산", "물타기 비교", "분할 매수")
                        else listOf("목표 평단", "추가 매수", "매도 손익")
                    titles.forEachIndexed { index, title ->
                        Tab(
                            selected = tab == index,
                            onClick = { tab = index },
                            modifier = Modifier.heightIn(min = 48.dp)
                                .semantics { contentDescription = title }
                        ) {
                            val short = if (planning && index == 1) "비교" else title.take(2)
                            Text(if (shortLabels) short else title, fontSize = 14.sp)
                        }
                    }
                }
            }
            if (planning) {
                plans.SaveableStateProvider(tab) {
                    when (tab) {
                        0 -> BudgetEntry(stock, holding)
                        1 -> if (holding != null) CompareBuys(holding, stock)
                            else Text("물타기 비교에는 기존 매수 기록이 필요합니다.")
                        2 -> SplitPlan(holding ?: Holding(BigDecimal.ZERO, BigDecimal.ZERO), stock)
                    }
                }
            } else if (holding != null && tab == 2) {
                NumberField("예상 매도가 (원)", sell) { sell = it }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NumberField("매수 수수료 (%)", buyFee, Modifier.weight(1f).widthIn(min = 160.dp * LocalDensity.current.fontScale), fee = true) { buyFee = it }
                    NumberField("매도 수수료 (%)", sellFee, Modifier.weight(1f).widthIn(min = 160.dp * LocalDensity.current.fontScale), fee = true) { sellFee = it }
                }
                Text("전량 매도 기준 · 빈 수수료는 0% · 세금 제외", style = MaterialTheme.typography.bodySmall)
                SaleResult(holding, sell, buyFee, sellFee)
            } else if (holding != null) {
                NumberField("추가 매수가 (원)", price) { price = it }
                if (tab == 0) {
                    NumberField("목표 평단가 (원)", target) { target = it }
                } else {
                    NumberField("추가 매수량 ($unit)", count, integer = stock) { count = it }
                }
                Text(
                    if (stock) "추가 매수는 1주 단위 · 수수료 제외" else "추가 매수량은 소수점 8자리까지 · 수수료 제외",
                    style = MaterialTheme.typography.bodySmall
                )
                val buy = price.tradeInput()
                val value = (if (tab == 0) target else count).tradeInput(integer = tab == 1 && stock)
                if (buy != null && value != null) {
                    val amount = if (tab == 0) holding.requiredQuantity(buy, value, stock) else value
                    when {
                        buy.signum() <= 0 || value.signum() <= 0 -> Text("0보다 큰 값을 입력해 주세요.")
                        amount == null -> Text("목표 평단가는 추가 매수가보다 높고 현재 평단가보다 낮아야 합니다.")
                        tab == 1 && amount.scale() > 8 -> Text("매수량은 소수점 8자리까지 입력해 주세요.")
                        else -> {
                            val after = holding.buy(buy, amount)
                            TradeSummary {
                                if (tab == 0) ResultLine("최소 추가 수량", amount.fmt() + unit)
                                ResultLine("추가 매수 금액", (buy * amount).fmt() + "원")
                                ResultLine("예상 평단가", after.average.fmt() + "원")
                                ResultLine("총 보유량", after.quantity.fmt() + unit)
                                ResultLine("총 매수 금액", after.cost.fmt() + "원")
                            }
                        }
                    }
                }
            }
            HorizontalDivider()
            Text("모의 계산 결과는 매수 기록에 저장되지 않습니다.", style = MaterialTheme.typography.bodySmall)
            Button(onClick = close, modifier = Modifier.fillMaxWidth()) {
                Text("닫기")
            }
        }
    }
}

@Composable
private fun SaleResult(holding: Holding, sell: String, entry: String, exit: String) {
    val price = sell.tradeInput() ?: return
    val buyFee = entry.ifEmpty { "0" }.tradeInput() ?: return
    val sellFee = exit.ifEmpty { "0" }.tradeInput() ?: return
    if (buyFee >= 100.toBigDecimal() || sellFee >= 100.toBigDecimal()) {
        return
    }
    val result = holding.sell(price, buyFee, sellFee)
    TradeSummary {
        ResultLine("순손익", result.profit.fmt() + "원")
        ResultLine("수익률", result.returnRate.toPlainString() + "%")
        ResultLine("매수·매도 수수료", result.fees.fmt() + "원")
        ResultLine("매도 후 수령액", result.netProceeds.fmt() + "원")
    }
}
