package com.wonddak.coinaverage.ui.dialog

import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wonddak.coinaverage.ui.common.CommonText
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2


internal val LocalDialogInsets = compositionLocalOf<PaddingValues?> { null }

@Composable
internal fun PaneDialog(onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    val inset = LocalDialogInsets.current ?: PaddingValues(0.dp)
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(decorFitsSystemWindows = false, usePlatformDefaultWidth = false)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(Modifier.matchParentSize().pointerInput(onDismissRequest) {
                detectTapGestures { onDismissRequest() }
            })
            Box(
                Modifier.fillMaxSize().padding(inset).consumeWindowInsets(inset)
                    .safeDrawingPadding().padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                content()
            }
        }
    }
}

@Composable
fun DialogBase(
    onDismissRequest: () -> Unit,
    title: String? = null,
    actions: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    PaneDialog(onDismissRequest) {
        Surface(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
                .border(2.dp, MATCH1, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = MATCH2
        ) {
            Column(Modifier.padding(12.dp)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f, fill = false).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(4.dp)
                ) {
                    if (title != null) {
                        CommonText(title, textSize = 17f, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                    }
                    content()
                }
                if (actions != null) {
                    Spacer(Modifier.height(8.dp))
                    actions()
                }
            }
        }
    }
}

@Composable
internal fun DialogActions(
    confirm: String,
    dismiss: () -> Unit,
    enabled: Boolean = true,
    action: () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val required = confirm.length * 16f * LocalDensity.current.fontScale + 16
        if (maxWidth < (required * 2 + 8).dp) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DialogButton(confirm, Modifier.fillMaxWidth(), enabled = enabled, onClick = action)
                DialogButton("취소", Modifier.fillMaxWidth(), onClick = dismiss)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DialogButton(confirm, Modifier.weight(1f), enabled = enabled, onClick = action)
                DialogButton("취소", Modifier.weight(1f), onClick = dismiss)
            }
        }
    }
}

@Composable
fun DialogButton(
    text: String,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Normal,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp).alpha(if (enabled) 1f else 0.45f),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        border = BorderStroke(1.dp, MATCH1),
        enabled = enabled,
        shape = RoundedCornerShape(10.dp)
    ) {
        CommonText(
            text = text,
            textAlign = TextAlign.Center,
            fontWeight = fontWeight
        )
    }
}