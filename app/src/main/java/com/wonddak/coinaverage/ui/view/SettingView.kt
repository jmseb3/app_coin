package com.wonddak.coinaverage.ui.view

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.wonddak.coinaverage.ui.dialog.ConfirmDialog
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
import com.wonddak.coinaverage.noRippleClickable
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MATCH2)
            .verticalScroll(rememberScrollState())
    ) {
        SectionOption(viewModel)
        SectionData()
        SectionEtc(rewardEnd, showReward)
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
            text = "소수점 표시 형식 변경",
            description = "앱 내의 보여지는 소수점 자리수를 변경합니다."
        ) {
            showFormatDialog = true
        }
        HorizontalDivider(color = MATCH1)
        SectionRow(
            painter = painterResource(id = R.drawable.baseline_filter_center_focus_24),
            text = "입력 후 다음 항목으로 이동",
            description = "항목 입력 후 커서 이동여부를 변경합니다.",
            otherContent = {
                Switch(
                    checked = next,
                    onCheckedChange = {
                        updateCheck()
                    },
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
private fun SectionData() {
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
                showToast("에러 발생! 올바른 위치를 지정해주세요.")
            } else {
                dataManager.export(
                    fileUri,
                    { showToast("저장에 실패했습니다.")}
                ) {
                    showToast("성공적으로 저장되었습니다.")
                }
            }
        }
    var pendingFile by rememberSaveable { mutableStateOf<Uri?>(null) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        pendingFile = it
    }
    pendingFile?.let { uri ->
        ConfirmDialog(
            message = "백업한 종목을 현재 목록에 추가할까요? 같은 파일을 다시 불러오면 종목이 중복됩니다.",
            confirmText = "불러오기",
            onDismissRequest = { pendingFile = null }
        ) {
            dataManager.import(uri, { showToast("백업 파일을 불러오지 못했습니다.") }) {
                showToast("종목을 추가했습니다.")
            }
        }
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
        "광고 제거 종료 시간 " + SimpleDateFormat("yyyy-MM-dd HH:mm").format(rewardEnd)
    }
    SectionView(section = "기타") {
        SectionRow(
            painter = painterResource(id = R.drawable.baseline_ads_click_24),
            text = "광고 보고 배너 숨기기",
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
    otherContent: (@Composable () -> Unit)? = null,
    action: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MATCH1)
            .noRippleClickable {
                action()
            }
            .heightIn(min = 80.dp)
            .padding(5.dp),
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
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = maple
            )
            if (description != null) {
                Text(
                    text = description,
                    color = MATCH2,
                    fontSize = 11.sp,
                    fontFamily = maple
                )
            }
        }
        if (otherContent != null) {
            otherContent()
        }
    }
}
