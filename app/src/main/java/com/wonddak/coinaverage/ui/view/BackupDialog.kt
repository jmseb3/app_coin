package com.wonddak.coinaverage.ui.view

import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.wonddak.coinaverage.ui.common.CommonText
import com.wonddak.coinaverage.ui.dialog.ConfirmDialog
import com.wonddak.coinaverage.ui.dialog.DialogBase
import com.wonddak.coinaverage.util.DataManager
import com.wonddak.coinaverage.util.duplicateCount
import java.io.IOException

@Composable
internal fun BackupDialog(uri: Uri, names: List<String>, onDismiss: () -> Unit, retry: () -> Unit) {
    val context = LocalContext.current
    val manager = DataManager.getInstance(context)
    var preview by remember(uri) { mutableStateOf<DataManager.SimpleData?>(null) }
    var error by remember(uri) { mutableStateOf<String?>(null) }
    LaunchedEffect(uri) {
        try {
            preview = manager.preview(uri)
        } catch (_: IllegalArgumentException) {
            error = "앱에서 내보낸 올바른 .cData 파일을 선택해 주세요."
        } catch (_: IOException) {
            error = "파일을 읽을 수 없습니다. 저장 위치를 확인해 주세요."
        } catch (_: SecurityException) {
            error = "파일 접근 권한이 없습니다. 파일을 다시 선택해 주세요."
        }
    }
    val backup = preview
    when {
        error != null -> ConfirmDialog("백업을 열 수 없습니다", "다시 선택", onDismiss, error, retry)
        backup == null -> DialogBase(onDismiss) { CommonText("백업 파일을 확인하고 있습니다.") }
        else -> {
            val duplicates = backup.duplicateCount(names)
            ConfirmDialog(
                message = "종목 ${backup.data.size}개를 추가할까요?",
                description = if (duplicates > 0) "같은 이름이 ${duplicates}개 있습니다. 기존 종목을 유지하고 별도로 추가합니다."
                    else "기존 종목은 유지됩니다.",
                confirmText = "불러오기",
                onDismissRequest = onDismiss
            ) {
                manager.import(backup, {
                    Toast.makeText(context, "백업을 저장하지 못했습니다.", Toast.LENGTH_LONG).show()
                }) {
                    Toast.makeText(context, "종목 ${backup.data.size}개를 추가했습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
