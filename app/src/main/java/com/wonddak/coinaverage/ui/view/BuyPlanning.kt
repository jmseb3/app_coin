package com.wonddak.coinaverage.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.averageChange
import com.wonddak.coinaverage.Holding
import com.wonddak.coinaverage.budgetBuy
import java.math.BigDecimal

@Composable
internal fun BudgetEntry(
    stock: Boolean, holding: Holding?, initialPrice: String = "",
    apply: ((BigDecimal, BigDecimal) -> Unit)? = null
) {
    var price by rememberSaveable { mutableStateOf(initialPrice) }
    var budget by rememberSaveable { mutableStateOf("") }
    val unit = if (stock) "주" else "개"
    NumberField("매수가 (원)", price) { price = it }
    NumberField("투자 예산 (원)", budget) { budget = it }
    Text(if (stock) "1주 단위 · 수수료 제외" else "소수점 8자리까지 내림 · 수수료 제외",
        style = MaterialTheme.typography.bodySmall)
    val buy = budgetBuy(price.tradeInput() ?: return, budget.tradeInput() ?: return, stock)
    if (buy == null) {
        Text("매수가와 예산은 0보다 커야 합니다.")
        return
    }
    if (buy.quantity.signum() == 0) {
        Text("예산이 최소 매수 금액보다 작습니다.")
        return
    }
    TradeSummary {
        ResultLine("매수 가능 수량", buy.quantity.fmt() + unit)
        ResultLine("실제 매수 금액", buy.spent.fmt() + "원")
        ResultLine("남은 예산", buy.remaining.fmt() + "원")
        if (holding != null) {
            ResultLine("예상 평단가", holding.buy(buy.price, buy.quantity).average.fmt() + "원")
        }
    }
    if (apply != null) {
        Button(onClick = { apply(buy.price, buy.quantity) }, modifier = Modifier.fillMaxWidth()) {
            Text("매수가와 수량 적용")
        }
    }
}

@Composable
internal fun AmountSheet(
    position: Int, stock: Boolean, price: String, close: () -> Unit,
    apply: (BigDecimal, BigDecimal) -> Unit
) {
    TradeContainer(close) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${position}차 매수 · 금액으로 입력", style = MaterialTheme.typography.titleMedium)
            Text("적용하면 이 행의 매수가와 수량이 바뀝니다.")
            BudgetEntry(stock, null, price, apply)
            TextButton(onClick = close, modifier = Modifier.fillMaxWidth()) { Text("취소") }
        }
    }
}

@Composable
internal fun CompareBuys(holding: Holding, stock: Boolean) {
    var price by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    val unit = if (stock) "주" else "개"
    NumberField("추가 매수가 (원)", price) { price = it }
    NumberField("기준 매수량 ($unit)", quantity, integer = stock) { quantity = it }
    Text("기준 수량의 1·2·3·5·10배를 각각 매수할 때의 평단 변화입니다. 수수료 제외",
        style = MaterialTheme.typography.bodySmall)
    val buy = price.tradeInput() ?: return
    val base = quantity.tradeInput(stock) ?: return
    if (buy.signum() <= 0 || base.signum() <= 0 || base.scale() > 8) {
        Text("양수를 입력해 주세요. 수량은 소수점 8자리까지 가능합니다.")
        return
    }
    listOf(1, 2, 3, 5, 10).forEach { multiple ->
        val count = base * multiple.toBigDecimal()
        val after = holding.buy(buy, count)
        TradeSummary {
            ResultLine(count.fmt() + unit + " 추가", (buy * count).fmt() + "원")
            ResultLine("예상 평단가", after.average.fmt() + "원")
            ResultLine("평단 변화율", after.averageChange(holding).toPlainString() + "%")
        }
    }
}
