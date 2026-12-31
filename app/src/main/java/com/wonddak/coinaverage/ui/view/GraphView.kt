package com.wonddak.coinaverage.ui.view

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.toRecoveryRate
import com.wonddak.coinaverage.ui.common.CommonTextField
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2
import com.wonddak.coinaverage.ui.theme.maple
import java.text.DecimalFormat

@Composable
fun GraphView() {
    val title1 = "손실률"
    val title2 = "필요 수익률"
    val itemList = listOf(
        title1, title2,
        "3%", "3.09%",
        "5%", "5.26%",
        "10%", "11.11%",
        "20%", "25%",
        "30%", "42.86%",
        "40%", "66.67%",
        "50%", "100%",
        "60%", "150%",
        "70%", "233.33%",
        "80%", "400%",
        "90%", "900%"
    )
    val dec = remember { DecimalFormat("0.00") }

    var input by rememberSaveable {
        mutableStateOf("")
    }
    val percent = remember(input) { input.toRecoveryRate()?.let(dec::format).orEmpty() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MATCH2)
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CommonTextField(
            value = input,
            onValueChange = { input = it },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            ),
            labelText = title1,
            isError = input.isNotEmpty() && percent.isEmpty(),
            trailingIcon = {
                Text(
                    text = "%",
                    color = MATCH1
                )
            },
        )
        if (input.isNotEmpty() && percent.isEmpty()) {
            Text("손실률은 0% 이상 100% 미만으로 입력해 주세요.", color = MATCH1)
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text("원금 회복에 필요한 수익률", color = MATCH1)
        Text(
            text = if (percent.isEmpty()) "—" else "$percent%",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )

        Column(
            Modifier.padding(top = 10.dp)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MATCH1)
        ) {
            itemList.chunked(2).forEach { pair ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    pair.forEach { cell ->
                        Text(
                            text = cell,
                            modifier = Modifier.weight(1f).padding(6.dp),
                            textAlign = TextAlign.Center,
                            fontFamily = maple,
                            color = MATCH2
                        )
                    }
                }
                HorizontalDivider(color = MATCH2)
            }
        }
    }
}
