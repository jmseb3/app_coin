package com.wonddak.coinaverage.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.Holding
import com.wonddak.coinaverage.splitPlan
import java.math.BigDecimal

@Composable
internal fun SplitPlan(initial: Holding, stock: Boolean) {
    var total by rememberSaveable { mutableStateOf("") }
    var first by rememberSaveable { mutableStateOf("") }
    var gap by rememberSaveable { mutableStateOf("") }
    var rounds by rememberSaveable { mutableStateOf("3") }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var ratios by rememberSaveable { mutableStateOf(List(10) { "1" }) }

    NumberField("총 투자 예산 (원)", total) { total = it }
    NumberField("첫 매수가 (원)", first) { first = it }
    NumberField("회차별 가격 하락폭 (원)", gap) { gap = it }
    NumberField("분할 횟수 (2~10회)", rounds, integer = true) { rounds = it }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("균등", "증액", "직접 설정").forEachIndexed { i, title ->
            FilterChip(selected = mode == i, onClick = { mode = i }, label = { Text(title) })
        }
    }
    val n = rounds.toIntOrNull()
    if (n == null || n !in 2..10) {
        Text("분할 횟수는 2회부터 10회까지입니다.")
        return
    }
    Text(when (mode) {
        0 -> "회차마다 같은 예산을 배정합니다."
        1 -> "1 : 2 : … : $n 비율로 회차마다 예산을 늘립니다."
        else -> "회차별 비중을 입력하세요. 예를 들어 1, 1, 2는 25%, 25%, 50%입니다."
    }, style = MaterialTheme.typography.bodySmall)
    if (mode == 2) repeat(n) { i ->
        NumberField("${i + 1}차 비중", ratios[i]) { input ->
            ratios = ratios.mapIndexed { j, old -> if (i == j) input else old }
        }
    }
    val weights = List(n) { i ->
        when (mode) {
            0 -> BigDecimal.ONE
            1 -> (i + 1).toBigDecimal()
            else -> ratios[i].tradeInput() ?: BigDecimal.ZERO
        }
    }
    val steps = splitPlan(initial, total.tradeInput() ?: return, first.tradeInput() ?: return,
        gap.tradeInput() ?: return, weights, stock)
    if (steps.isEmpty()) {
        Text("각 회차의 예산, 비중, 매수가가 모두 0보다 커야 합니다.")
        return
    }
    val unit = if (stock) "주" else "개"
    val last = steps.last().holding
    Text("기존 보유량 포함 · 회차별 잔액 이월 없음 · 수수료 제외", style = MaterialTheme.typography.bodySmall)
    TradeSummary {
        ResultLine("총 추가 매수량", (last.quantity - initial.quantity).fmt() + unit)
        ResultLine("실제 투자금", (last.cost - initial.cost).fmt() + "원")
        ResultLine("남은 예산", steps.sumOf { it.buy.remaining }.fmt() + "원")
        if (last.quantity.signum() > 0) ResultLine("최종 평단가", last.average.fmt() + "원")
    }
    steps.forEachIndexed { i, (buy, holding) ->
        TradeSummary {
            ResultLine("${i + 1}차 매수가", buy.price.fmt() + "원")
            ResultLine("배정 예산", buy.budget.fmt() + "원")
            ResultLine("매수량", buy.quantity.fmt() + unit)
            ResultLine("매수 금액", buy.spent.fmt() + "원")
            if (buy.quantity.signum() == 0) Text("최소 매수 금액 미만")
            if (holding.quantity.signum() > 0) ResultLine("누적 평단가", holding.average.fmt() + "원")
        }
    }
}
