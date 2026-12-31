package com.wonddak.coinaverage.ui.dialog

import androidx.compose.runtime.Composable
import com.wonddak.coinaverage.ui.common.CommonText

@Composable
fun ConfirmDialog(
    message: String,
    confirmText: String,
    onDismissRequest: () -> Unit,
    description: String? = null,
    action: () -> Unit
) {
    DialogBase(
        onDismissRequest = onDismissRequest,
        title = message,
        actions = {
            DialogActions(confirmText, onDismissRequest) {
                action()
                onDismissRequest()
            }
        }
    ) {
        description?.let { CommonText(it) }
    }
}
