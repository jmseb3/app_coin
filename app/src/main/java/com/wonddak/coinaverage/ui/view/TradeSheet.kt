package com.wonddak.coinaverage.ui.view

import com.wonddak.coinaverage.ui.common.GroupedNumber
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.wonddak.coinaverage.ui.dialog.PaneDialog
import com.wonddak.coinaverage.ui.dialog.LocalDialogInsets
import com.wonddak.coinaverage.incomplete
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.Holding
import com.wonddak.coinaverage.holding
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TradeSheet(item: CoinInfoAndCoinDetail, close: () -> Unit) {
    val stock = item.coinInfo.isStock
    val unit = if (stock) "주" else "개"
    val holding = remember(item) { item.holding() }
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
            if (holding == null) {
                val index = item.coinDetailList.indexOfFirst { it.incomplete }
                Text(if (index >= 0) "${index + 1}차 매수는 합계에서 제외됐어요. 두 칸을 모두 채우거나 비운 뒤 다시 계산해 주세요."
                    else "매수가와 매수량을 모두 입력해 주세요.")
                TextButton(onClick = close) { Text("매수 기록으로 돌아가기") }
                return@Column
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("현재 평단 ${holding.average.fmt()}원")
                Text("보유 ${holding.quantity.fmt()}$unit")
            }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val shortLabels = maxWidth < 252.dp * LocalDensity.current.fontScale
                PrimaryTabRow(selectedTabIndex = tab, containerColor = MATCH1, contentColor = MATCH2) {
                    listOf("목표 평단", "추가 매수", "매도 손익").forEachIndexed { index, title ->
                        Tab(
                            selected = tab == index,
                            onClick = { tab = index },
                            modifier = Modifier.heightIn(min = 48.dp)
                                .semantics { contentDescription = title }
                        ) {
                            Text(if (shortLabels) title.take(2) else title, fontSize = 14.sp)
                        }
                    }
                }
            }
            if (tab == 2) {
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
            } else {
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

@Composable
private fun NumberField(
    label: String, value: String, modifier: Modifier = Modifier,
    integer: Boolean = false, fee: Boolean = false, update: (String) -> Unit
) {
    val number = value.tradeInput(integer)
    val error = when {
        value.isEmpty() -> null
        number == null && integer -> "정수로 입력해 주세요."
        number == null -> "쉼표 없이 숫자와 소수점 하나만 입력해 주세요."
        fee && number >= 100.toBigDecimal() -> "수수료는 100% 미만입니다."
        else -> null
    }
    OutlinedTextField(
        visualTransformation = GroupedNumber,
        value = value,
        onValueChange = update,
        isError = error != null,
        supportingText = if (error == null) null else ({ Text(error) }),
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = if (integer) KeyboardType.Number else KeyboardType.Decimal)
    )
}

@Composable
private fun TradeSummary(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MATCH2,
        contentColor = MATCH1
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label)
        Text(value, Modifier.weight(1f), textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
    }
}

private fun BigDecimal.fmt(): String {
    val display = DecimalFormat("#,##0.########", DecimalFormatSymbols(Locale.KOREA)).format(this)
    return if (signum() != 0 && (display == "0" || display == "-0")) stripTrailingZeros().toPlainString() else display
}

@Composable
private fun TradeContainer(close: () -> Unit, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme.copy(
        primary = MATCH2, onPrimary = MATCH1,
        surface = MATCH1, onSurface = MATCH2, onSurfaceVariant = MATCH2,
        outline = MATCH2, outlineVariant = MATCH2.copy(alpha = 0.35f)
    )
    MaterialTheme(colorScheme = colors) {
        TradeSurface(close, content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TradeSurface(close: () -> Unit, content: @Composable () -> Unit) {
    if (LocalDialogInsets.current != null) {
        PaneDialog(close) {
            Surface(
                Modifier.widthIn(max = 640.dp).padding(vertical = 8.dp),
                color = MATCH1,
                contentColor = MATCH2,
                shape = MaterialTheme.shapes.large
            ) {
                Box(Modifier.padding(top = 16.dp)) { content() }
            }
        }
        return
    }
    ModalBottomSheet(
        onDismissRequest = close,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        containerColor = MATCH1,
        contentColor = MATCH2
    ) {
        content()
    }
}
