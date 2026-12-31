package com.wonddak.coinaverage.ui.main

import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.Icons
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.wonddak.coinaverage.R
import com.wonddak.coinaverage.ui.common.CommonText
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarView(
    title: String,
    showAdd: Boolean,
    openDrawer :() -> Unit,
    addDialog :() -> Unit
) {
    TopAppBar(
        title = {
            CommonText(
                text = title,
                maxLines = 1,
                color = MATCH2
            )
        },
        navigationIcon = {
            IconButton(onClick = openDrawer) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_baseline_menu_24),
                    contentDescription = "메뉴 열기",
                    tint = MATCH2
                )
            }
        },
        actions = {
            AnimatedVisibility(showAdd) {
                IconButton(onClick = addDialog) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "종목 추가",
                        tint = MATCH2
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MATCH1
        )
    )
}