package com.wonddak.coinaverage.ui.main

import com.wonddak.coinaverage.ui.theme.MATCH1
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.clickable
import android.content.ClipboardManager
import android.content.ClipData
import androidx.core.net.toUri
import android.widget.Toast
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.Const
import com.wonddak.coinaverage.R
import com.wonddak.coinaverage.ui.common.CommonText
import com.wonddak.coinaverage.ui.theme.MATCH2

@Composable
fun DrawerView(
    route: String?,
    closeDrawer: () -> Unit,
    navigation: (String) -> Unit
) {
    val context = LocalContext.current
    fun open(intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
    Column(
        modifier = Modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth(0.88f)
            .fillMaxHeight()
            .background(Color.White)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(10.dp)
    ) {
        CommonText(
            text = "코인·주식 평단 계산기",
            color = MATCH2,
            modifier = Modifier.padding(10.dp)
        )
        HorizontalDivider()
        NavigationDrawerItem(
            label = "메인",
            active = route == Const.Nav.Main,
            res = R.drawable.ic_baseline_home_24
        ) {
            navigation(Const.Nav.Main)
            closeDrawer()
        }
        NavigationDrawerItem(
            label = "종목 목록",
            active = route == Const.Nav.List,
            res = R.drawable.ic_baseline_format_list_numbered_24
        ) {
            navigation(Const.Nav.List)
            closeDrawer()
        }
        NavigationDrawerItem(
            label = "손실 복구율 계산기",
            active = route == Const.Nav.Chart,
            res = R.drawable.ic_baseline_bar_chart_24
        ) {
            navigation(Const.Nav.Chart)
            closeDrawer()
        }
        HorizontalDivider()
        NavigationDrawerItem(
            label = "설정",
            active = route == Const.Nav.Setting,
            res = R.drawable.ic_baseline_settings_24
        ) {
            navigation(Const.Nav.Setting)
            closeDrawer()
        }
        HorizontalDivider()
        NavigationDrawerItem(
            label = "문의하기",
            res = R.drawable.ic_baseline_email_24
        ) {
            val address = "jmseb2@gmail.com"
            val email = Intent(Intent.ACTION_SENDTO, "mailto:$address".toUri())
                .putExtra(Intent.EXTRA_SUBJECT, "코인 평단 계산 도우미 문의")
            if (!open(email)) {
                context.getSystemService(ClipboardManager::class.java)
                    .setPrimaryClip(ClipData.newPlainText("문의 이메일", address))
                Toast.makeText(context, "메일 앱이 없어 문의 주소를 복사했습니다. $address", Toast.LENGTH_LONG).show()
            }
        }
        NavigationDrawerItem(
            label = "평가하기",
            res = R.drawable.ic_baseline_star_24
        ) {
            val id = context.packageName
            if (!open(Intent(Intent.ACTION_VIEW, "market://details?id=$id".toUri())) &&
                !open(Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$id".toUri()))
            ) {
                Toast.makeText(context, "Play 스토어나 브라우저를 설치한 후 다시 시도해 주세요.", Toast.LENGTH_LONG).show()
            }
        }
    }
}

@Composable
fun NavigationDrawerItem(
    label: String,
    @DrawableRes res: Int = 0,
    active: Boolean = false,
    action: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (active) MATCH1 else Color.Transparent)
            .semantics { selected = active }
            .clickable {
                action()
            }
            .padding(horizontal = 10.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (res != 0) {
            Icon(
                painterResource(id = res),
                contentDescription = null,
                tint = MATCH2,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(15.dp))
        }
        CommonText(
            text = label,
            color = MATCH2
        )
    }
}