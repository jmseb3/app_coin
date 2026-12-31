package com.wonddak.coinaverage.ui.dialog

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.Const
import com.wonddak.coinaverage.toFormat
import com.wonddak.coinaverage.ui.common.CommonText
import com.wonddak.coinaverage.ui.theme.MATCH1

@Composable
fun FormatDialog(nowFormat: String, onDismissRequest: () -> Unit, action: (String) -> Unit) {
    DialogBase(onDismissRequest, "소수점 표시 형식") {
        Column(Modifier.selectableGroup()) {
            Const.DecFormat.entries.forEachIndexed { index, format ->
                val selected = format.dec == nowFormat
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        .selectable(selected, role = Role.RadioButton) { action(format.dec) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected, onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = MATCH1, unselectedColor = MATCH1),
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    val label = if (index == 0) "정수" else "소수점 ${index}자리"
                    val example = "1234.5678".toBigDecimal().toFormat(format)
                    BoxWithConstraints(Modifier.weight(1f)) {
                        if (maxWidth < 200.dp * LocalDensity.current.fontScale) {
                            Column {
                                CommonText(label)
                                CommonText(example, textSize = 14f)
                            }
                        } else {
                            Row {
                                CommonText(label, modifier = Modifier.weight(1f))
                                CommonText(example)
                            }
                        }
                    }
                }
            }
        }
    }
}
