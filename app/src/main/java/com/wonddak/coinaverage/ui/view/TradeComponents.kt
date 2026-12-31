package com.wonddak.coinaverage.ui.view

import com.wonddak.coinaverage.ui.common.GroupedNumber
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.wonddak.coinaverage.ui.dialog.PaneDialog
import com.wonddak.coinaverage.ui.dialog.LocalDialogInsets
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
internal fun NumberField(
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
internal fun TradeSummary(content: @Composable () -> Unit) {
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
internal fun ResultLine(label: String, value: String) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label)
        Text(value, Modifier.weight(1f), textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
    }
}

internal fun BigDecimal.fmt(): String {
    val display = DecimalFormat("#,##0.########", DecimalFormatSymbols(Locale.KOREA)).format(this)
    return if (signum() != 0 && (display == "0" || display == "-0")) stripTrailingZeros().toPlainString() else display
}

@Composable
internal fun TradeContainer(close: () -> Unit, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme.copy(
        primary = MATCH2, onPrimary = MATCH1,
        secondaryContainer = MATCH2, onSecondaryContainer = MATCH1,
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
