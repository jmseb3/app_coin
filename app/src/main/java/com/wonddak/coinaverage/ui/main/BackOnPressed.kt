package com.wonddak.coinaverage.ui.main

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.platform.LocalContext

@Composable
fun BackOnPressedExitApp() {
    val context = LocalContext.current
    val backPressedTime = remember { mutableLongStateOf(0L) }

    BackHandler() {
        if(System.currentTimeMillis() - backPressedTime.longValue <= 2000L) {
            // 앱 종료
            (context as Activity).finish()
        } else {
            Toast.makeText(context, "한 번 더 누르시면 앱이 종료됩니다.", Toast.LENGTH_SHORT).show()
        }
        backPressedTime.longValue = System.currentTimeMillis()
    }
}