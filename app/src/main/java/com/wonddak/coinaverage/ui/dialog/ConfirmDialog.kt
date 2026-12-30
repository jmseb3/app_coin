package com.wonddak.coinaverage.ui.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ConfirmDialog(
    message: String,
    confirmText: String,
    onDismissRequest: () -> Unit,
    action: () -> Unit
) {
    DialogBase(
        onDismissRequest = onDismissRequest,
        title = message
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ){
            DialogButton(
                text = confirmText,
                modifier = Modifier.weight(1f)
            ) {
                action()
                onDismissRequest()
            }
            DialogButton(
                text = "취소",
                modifier = Modifier.weight(1f)
            ) {
                onDismissRequest()
            }
        }
    }
}