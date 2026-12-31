package com.wonddak.coinaverage.ui.main

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.wonddak.coinaverage.R

internal enum class BannerMode { Hidden, Fixed, Adaptive }

internal fun bannerMode(width: Dp, height: Dp): BannerMode = when {
    width < 320.dp || height < 480.dp -> BannerMode.Hidden
    width < 600.dp -> BannerMode.Fixed
    else -> BannerMode.Adaptive
}

@Composable
internal fun AdvertView(paneHeight: Dp, keyboardVisible: Boolean) {
    if (LocalInspectionMode.current) return
    // Keep the same AdView when the keyboard opens, without reserving input space.
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().then(
            if (keyboardVisible) Modifier.height(0.dp).clipToBounds() else Modifier
        ),
        contentAlignment = Alignment.TopCenter
    ) {
        val mode = bannerMode(maxWidth, paneHeight)
        if (mode == BannerMode.Hidden) return@BoxWithConstraints
        val context = LocalContext.current
        val width = maxWidth.value.toInt()
        val orientation = LocalConfiguration.current.orientation
        val size = remember(context, mode, width, paneHeight, orientation) {
            if (mode == BannerMode.Fixed) AdSize.BANNER
            else AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, width)
                .takeIf { it.height > 0 && it.width in 1..width } ?: AdSize.BANNER
        }
        key(size.width, size.height, mode) {
            var failed by remember { mutableStateOf(false) }
            AndroidView(
                modifier = if (failed) Modifier.height(0.dp).clipToBounds()
                else Modifier.padding(bottom = 12.dp).size(size.width.dp, size.height.dp),
                factory = { viewContext ->
                    AdView(viewContext).apply {
                        setAdSize(size)
                        adUnitId = viewContext.getString(R.string.banner_ad_unit_id)
                        adListener = object : AdListener() {
                            override fun onAdFailedToLoad(error: LoadAdError) {
                                failed = true
                            }

                            override fun onAdLoaded() {
                                failed = false
                            }
                        }
                        loadAd(AdRequest.Builder().build())
                    }
                },
                onRelease = { it.destroy() }
            )
        }
    }
}
