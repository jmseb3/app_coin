package com.wonddak.coinaverage.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.ui.dialog.ConfirmDialog
import com.wonddak.coinaverage.ui.dialog.LocalDialogInsets
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PaneDialogTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun dialogStaysAboveHorizontalHinge() = checkPane(false)

    @Test
    fun dialogStaysLeftOfVerticalHinge() = checkPane(true)

    private fun checkPane(vertical: Boolean) {
        var limit = 0
        compose.setContent {
            val window = LocalWindowInfo.current
            val size = window.containerDpSize
            val start = if (vertical) size.width * 0.65f else size.height * 0.55f
            limit = if (vertical) (window.containerSize.width * 0.65f).toInt()
                else (window.containerSize.height * 0.55f).toInt()
            val panes = paneInsets(size.width, size.height, true, vertical, start, start + 8.dp)
            CompositionLocalProvider(LocalDialogInsets provides panes.dialogInsets) {
                ConfirmDialog("확인할까요?", "확인", {}) {}
            }
        }
        for (label in listOf("확인", "취소")) {
            val bounds = compose.onNodeWithText(label).assertIsDisplayed().fetchSemanticsNode().boundsInWindow
            assertTrue(if (vertical) bounds.right <= limit else bounds.bottom <= limit)
        }
    }
}
