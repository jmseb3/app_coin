package com.wonddak.coinaverage.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.R
import com.wonddak.coinaverage.getCountString
import com.wonddak.coinaverage.getPriceString
import com.wonddak.coinaverage.room.CoinDetail
import com.wonddak.coinaverage.toFormat
import com.wonddak.coinaverage.ui.common.CommonText
import com.wonddak.coinaverage.ui.common.CommonTextField
import com.wonddak.coinaverage.ui.dialog.ConfirmDialog
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2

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
    updatePrice: (price: String) -> Unit,
    updateCount: (count: String) -> Unit
) {
    val focusManager = LocalFocusManager.current

    var price by remember {
        mutableStateOf(TextFieldValue(item.getPriceString()))
    }
    var count by remember {
        mutableStateOf(TextFieldValue(item.getCountString()))
    }

    LaunchedEffect(item.coinPrice) {
        price = TextFieldValue(item.getPriceString())
    }
    LaunchedEffect(item.coinCount) {
        count = TextFieldValue(item.getCountString())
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
    val priceError = price.text.isNotEmpty() && !price.text.isTradeNumber()
    val countError = count.text.isNotEmpty() && !count.text.isTradeNumber()
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MATCH1
        ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CommonText(
                    text = "# $position",
                    color = MATCH2,
                )
                CommonTextField(
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                onFocus()
                                val text = price.text
                                price = price.copy(selection = TextRange(0, text.length))
                            } else {
                                if (!priceError) updatePrice(price.text)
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
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                onFocus()
                                val text = count.text
                                count = count.copy(selection = TextRange(0, text.length))
                            } else {
                                if (!countError) updateCount(count.text)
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

            if (priceError || countError) {
                CommonText("저장할 수 없는 값입니다. 0 이상의 숫자를 입력해 주세요.", color = MATCH2)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    focusManager.clearFocus()
                    resetting = true
                }) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_restore_24),
                        contentDescription = "매수 기록 $position 초기화",
                        tint = MATCH2
                    )
                }
                TextButton(onClick = {
                    focusManager.clearFocus()
                    deleting = true
                }) {
                    CommonText("삭제", color = MATCH2)
                }
                MainInfoRow(
                    modifier = Modifier.padding(10.dp),
                    section = "매수 금액",
                    info = if (priceError || countError) "—" else {
                        val cost = (price.text.toFloatOrNull() ?: 0f) * (count.text.toFloatOrNull() ?: 0f)
                        cost.takeIf { it > 0f && it.isFinite() }?.toFormat(dec, "원") ?: "—"
                    },
                    color = MATCH2
                )
            }
        }
    }
}


private val tradeNumber = Regex("[0-9]*[.]?[0-9]*")

private fun String.isTradeNumber(): Boolean =
    tradeNumber.matches(this) && toFloatOrNull()?.isFinite() == true
