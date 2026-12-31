package com.wonddak.coinaverage.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.flowWithLifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

internal data class Panes(
    val primary: PaddingValues,
    val secondary: PaddingValues?,
    val short: Boolean,
    val dialogInsets: PaddingValues? = null
)

@Composable
internal fun rememberPanes(activity: MainActivity, calculator: Boolean): Panes {
    val layout by remember(activity) {
        WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity)
            .flowWithLifecycle(activity.lifecycle)
    }.collectAsState(initial = null)
    val fold = layout?.displayFeatures?.filterIsInstance<FoldingFeature>()?.firstOrNull { it.isSeparating }
    val size = LocalWindowInfo.current.containerDpSize
    val density = LocalDensity.current
    val vertical = fold?.orientation == FoldingFeature.Orientation.VERTICAL
    val bounds = fold?.bounds
    val start = with(density) { (if (vertical) bounds?.left else bounds?.top)?.toDp() }
    val end = with(density) { (if (vertical) bounds?.right else bounds?.bottom)?.toDp() }
    return paneInsets(size.width, size.height, calculator, vertical, start, end)
}

internal fun paneInsets(
    width: Dp,
    height: Dp,
    calculator: Boolean,
    vertical: Boolean,
    start: Dp?,
    end: Dp?
): Panes {
    val extent = if (vertical) width else height
    // Fold bounds are absolute window coordinates, including system bars.
    if (start != null && end != null && start > 0.dp && end >= start && end < extent) {
        return if (vertical) {
            Panes(
                PaddingValues.Absolute(right = width - start),
                if (calculator) PaddingValues.Absolute(left = end) else null,
                height < 480.dp,
                PaddingValues.Absolute(right = width - start)
            )
        } else {
            Panes(
                PaddingValues(bottom = height - start),
                if (calculator) PaddingValues(top = end) else null,
                start < 480.dp,
                PaddingValues(bottom = height - start)
            )
        }
    }
    if (calculator && width >= 1024.dp && height >= 480.dp) {
        val sidebar = (width * 0.3f).coerceIn(320.dp, 420.dp)
        return Panes(PaddingValues(end = sidebar), PaddingValues(start = width - sidebar), false)
    }
    return Panes(PaddingValues(0.dp), null, height < 480.dp)
}
