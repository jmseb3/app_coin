package com.wonddak.coinaverage.ui.view

import com.wonddak.coinaverage.toFormat
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wonddak.coinaverage.R
import com.wonddak.coinaverage.ui.dialog.FormatDialog
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2
import com.wonddak.coinaverage.ui.theme.maple
import com.wonddak.coinaverage.util.DataManager
import com.wonddak.coinaverage.viewmodel.CoinViewModel
import java.text.SimpleDateFormat

@Composable
fun SettingView(
    rewardEnd: Long?,
    viewModel: CoinViewModel,
    showReward: () -> Unit
) {

    Box(Modifier.fillMaxSize().background(MATCH2), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
            SectionOption(viewModel)
            SectionData(viewModel)
            SectionEtc(rewardEnd, showReward)
        }
    }
}

@Composable
private fun SectionOption(
    viewModel: CoinViewModel
) {
    val next by viewModel.next.collectAsState()
    val dec by viewModel.dec.collectAsState()

    val updateCheck = {
        viewModel.setNext(!next)
    }

    var showFormatDialog by rememberSaveable {
        mutableStateOf(false)
    }
    val dismiss = {
        showFormatDialog = false
    }
    SectionView(section = "옵션") {
        SectionRow(
            painter = painterResource(id = R.drawable.baseline_text_format_24),
            text = "소수점 표시 형식 · ${"1234.5678".toBigDecimal().toFormat(dec)}",
            description = "매수 기록과 합계에 적용합니다. 0으로 반올림되는 작은 값은 그대로 표시합니다."
        ) {
            showFormatDialog = true
        }
        HorizontalDivider(color = MATCH1)
        SectionRow(
            painter = painterResource(id = R.drawable.baseline_filter_center_focus_24),
            text = "입력 후 다음 항목으로 이동",
            description = "키보드의 다음 키로 매수가와 수량을 차례로 입력합니다.",
            checked = next,
            otherContent = {
                Switch(
                    checked = next,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MATCH1,
                        checkedTrackColor = MATCH2
                    )
                )
            }
        ) {
            updateCheck()
        }
    }
    if (showFormatDialog) {
        FormatDialog(
            nowFormat = dec,
            onDismissRequest = dismiss
        ) { format ->
            viewModel.setDec(format)
            dismiss()
        }
    }
}

@Composable
private fun SectionData(viewModel: CoinViewModel) {
    val context = LocalContext.current
    val dataManager = DataManager.getInstance(context)

    val showToast  = {msg:String ->
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    val exportLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
            val fileUri = result.data?.data
            if (fileUri == null) {
                showToast("저장 위치를 다시 선택해 주세요.")
            } else {
                dataManager.export(
                    fileUri,
                    { showToast("저장에 실패했습니다.")}
                ) {
                    showToast("성공적으로 저장되었습니다.")
                }
            }
        }
    val existing by viewModel.totalCoinList.collectAsState()
    var pendingFile by rememberSaveable { mutableStateOf<Uri?>(null) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        pendingFile = it
    }
    pendingFile?.let { uri ->
        BackupDialog(
            uri = uri,
            names = existing.map { it.coinInfo.coinName },
            onDismiss = { pendingFile = null },
            retry = { importLauncher.launch(arrayOf("*/*")) }
        )
    }
    SectionView(section = "데이터") {
        SectionRow(
            painter = painterResource(id = R.drawable.baseline_cloud_upload_24),
            text = "내보내기",
            description = "현재 기기에 저장된 데이터를 파일로 내보냅니다."
        ) {
            Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(Intent.EXTRA_TITLE, "coinAvg_${System.currentTimeMillis()}.cData")
            }.let { intent ->
                exportLauncher.launch(intent)
            }
        }
        HorizontalDivider(color = MATCH1)
        SectionRow(
            painter = painterResource(id = R.drawable.baseline_cloud_download_24),
            text = "불러오기",
            description = "백업 파일(.cData)의 종목을 현재 목록에 추가합니다."
        ) {
            importLauncher.launch(arrayOf("*/*"))
        }
    }

}

@Composable
private fun SectionEtc(
    rewardEnd: Long?,
    showReward: () -> Unit
) {
    val description = if (rewardEnd == null) {
        "보상형 광고를 시청하면 24시간 동안 배너 광고가 표시되지 않습니다."
    } else {
        val end = SimpleDateFormat("M월 d일 HH:mm", java.util.Locale.KOREA).format(rewardEnd)
        "$end 까지 배너를 숨깁니다. 다시 시청하면 시청한 시점부터 24시간으로 갱신됩니다."
    }
    SectionView(section = "기타") {
        SectionRow(
            painter = painterResource(id = R.drawable.baseline_ads_click_24),
            text = if (rewardEnd == null) "광고 보고 배너 숨기기" else "배너 숨김 적용 중 · 다시 시청",
            description = description
        ) {
            showReward()
        }
    }
}

@Composable
private fun SectionView(
    section: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = section,
            fontSize = TextUnit(20f, TextUnitType.Sp),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(10.dp),
            color = MATCH1,
            fontFamily = maple
        )
        HorizontalDivider(color = MATCH1)
        Column() {
            content()

        }
        HorizontalDivider(color = MATCH1)
    }
}

@Composable
fun SectionRow(
    painter: Painter,
    text: String,
    description: String? = null,
    checked: Boolean? = null,
    otherContent: (@Composable () -> Unit)? = null,
    action: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MATCH1)
            .then(
                if (checked == null) Modifier.clickable(onClick = action)
                else Modifier.toggleable(checked, role = Role.Switch) { action() }
            )
            .heightIn(min = 80.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painter,
            contentDescription = null,
            tint = MATCH2
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = text,
                color = MATCH2,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = maple
            )
            if (description != null) {
                Text(
                    text = description,
                    color = MATCH2,
                    fontSize = 13.sp,
                    fontFamily = maple
                )
            }
        }
        if (otherContent != null) {
            otherContent()
        }
    }
}
