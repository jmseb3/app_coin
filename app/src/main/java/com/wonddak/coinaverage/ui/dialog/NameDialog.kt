package com.wonddak.coinaverage.ui.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.room.CoinInfoAndCoinDetail
import com.wonddak.coinaverage.ui.common.CommonTextField

@Composable
fun NameDialog(
    coinInfoAndCoinDetail: CoinInfoAndCoinDetail?,
    onDismissRequest: () -> Unit,
    action: (name: String, isStock: Boolean) -> Unit
) {
    val title = if (coinInfoAndCoinDetail == null) "새 종목 추가" else "종목 수정"
    val okText = if (coinInfoAndCoinDetail == null) "추가" else "수정"
    var name by rememberSaveable {
        mutableStateOf(coinInfoAndCoinDetail?.coinInfo?.coinName ?: "")
    }
    var isStock by rememberSaveable { mutableStateOf(coinInfoAndCoinDetail?.coinInfo?.isStock ?: false) }
    DialogBase(
        onDismissRequest = onDismissRequest,
        title = title,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(!isStock, { isStock = false }, { Text("코인", color = if (isStock) Color.White else Color.Black) })
            FilterChip(isStock, { isStock = true }, { Text("주식", color = if (isStock) Color.Black else Color.White) })
        }
        CommonTextField(
            value = name,
            onValueChange = {
                name = it
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            labelText = "이름"
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DialogButton(
                okText,
                modifier = Modifier.weight(1f),
                enabled = name.isNotBlank()
            ) {
                action(name.trim(), isStock)
                onDismissRequest()
            }
            DialogButton(
                "취소",
                modifier = Modifier.weight(1f)
            ) {
                onDismissRequest()
            }
        }
    }
}