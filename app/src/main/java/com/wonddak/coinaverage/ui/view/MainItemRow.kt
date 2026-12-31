package com.wonddak.coinaverage.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.getCountString
import com.wonddak.coinaverage.getPriceString
import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.toFormat
import com.wonddak.coinaverage.ui.common.CommonText
import com.wonddak.coinaverage.ui.common.CommonTextField
import com.wonddak.coinaverage.ui.dialog.ConfirmDialog
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2
import java.math.BigDecimal

@Composable
internal fun MainItemRow(
    item: CoinDetail,
    position: Int,
    dec: String,
    leftImeAction: ImeAction,
    rightImeAction: ImeAction,
    onFocus: () -> Unit,
    actionReset: () -> Unit,
    actionDelete: () -> Unit,
    updatePrice: (price: BigDecimal) -> Unit,
    updateCount: (count: BigDecimal) -> Unit
) {
    val focusManager = LocalFocusManager.current

    var price by rememberSaveable(item.id, item.coinPrice, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(item.getPriceString()))
    }
    var count by rememberSaveable(item.id, item.coinCount, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(item.getCountString()))
    }

    var deleting by remember { mutableStateOf(false) }
    var resetting by remember { mutableStateOf(false) }
    if (deleting || resetting) {
        ConfirmDialog(
            message = if (deleting) "${position}번째 매수 기록을 삭제할까요?" else "${position}번째 매수가와 수량을 지울까요?",
            confirmText = if (deleting) "삭제" else "초기화",
            onDismissRequest = {
                deleting = false
                resetting = false
            },
            action = {
                if (deleting) {
                    actionDelete()
                } else {
                    price = TextFieldValue("")
                    count = TextFieldValue("")
                    actionReset()
                }
            }
        )
    }
    val priceValue = price.text.tradeNumber()
    val countValue = count.text.tradeNumber()
    val cost = if (priceValue == null || countValue == null) "—" else {
        (priceValue * countValue).takeIf { it.signum() > 0 }?.toFormat(dec, "원") ?: "—"
    }
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MATCH1
        ),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(10.dp)) {
            val stack = maxWidth < 224.dp * LocalDensity.current.fontScale
            val fieldWidth = if (stack) maxWidth else (maxWidth - 10.dp) / 2
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    MainInfoRow(
                        modifier = Modifier.weight(1f),
                        section = "${position}차 매수",
                        info = cost,
                        color = MATCH2
                    )
                    RecordActions(position, onReset = {
                        focusManager.clearFocus()
                        resetting = true
                    }, onDelete = {
                        focusManager.clearFocus()
                        deleting = true
                    })
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                    maxItemsInEachRow = if (stack) 1 else 2
                ) {
                    CommonTextField(
                        modifier = Modifier
                            .width(fieldWidth)
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) {
                                    onFocus()
                                    val text = price.text
                                    price = price.copy(selection = TextRange(0, text.length))
                                } else {
                                    priceValue?.let(updatePrice)
                                }
                            },
                        color = MATCH2,
                        value = price,
                        onValueChange = {
                            price = it
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = leftImeAction
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(FocusDirection.Next)
                            },
                            onDone = {
                                focusManager.clearFocus()
                            }
                        ),
                        labelText = "매수가",
                    )
                    CommonTextField(
                        modifier = Modifier
                            .width(fieldWidth)
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) {
                                    onFocus()
                                    val text = count.text
                                    count = count.copy(selection = TextRange(0, text.length))
                                } else {
                                    countValue?.let(updateCount)
                                }
                            },
                        color = MATCH2,
                        value = count,
                        onValueChange = {
                            count = it
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = rightImeAction
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                focusManager.moveFocus(FocusDirection.Next)
                            },
                            onDone = {
                                focusManager.clearFocus()
                            }
                        ),
                        labelText = "매수량",
                    )
                }

                if (priceValue == null || countValue == null) {
                    CommonText("저장할 수 없는 값입니다. 0 이상의 숫자를 입력해 주세요.", color = MATCH2)
                }
            }
        }
    }
}

@Composable
private fun RecordActions(position: Int, onReset: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "매수 기록 $position 더보기", tint = MATCH2)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { CommonText("입력값 초기화", color = MATCH2) },
                onClick = {
                    expanded = false
                    onReset()
                }
            )
            DropdownMenuItem(
                text = { CommonText("행 삭제", color = MATCH2) },
                onClick = {
                    expanded = false
                    onDelete()
                }
            )
        }
    }
}

private val tradeNumber = Regex("[0-9]*[.]?[0-9]*")

private fun String.tradeNumber(): BigDecimal? =
    if (isEmpty()) BigDecimal.ZERO else takeIf(tradeNumber::matches)?.toBigDecimalOrNull()
