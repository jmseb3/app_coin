package com.wonddak.coinaverage.ui

import androidx.compose.ui.unit.dp
import com.wonddak.coinaverage.ui.main.BannerMode
import com.wonddak.coinaverage.ui.main.bannerMode
import org.junit.Assert.assertEquals
import org.junit.Test

class BannerModeTest {
    @Test
    fun skipWhenBannerOrContentCannotFit() {
        assertEquals(BannerMode.Hidden, bannerMode(319.dp, 800.dp))
        assertEquals(BannerMode.Hidden, bannerMode(720.dp, 479.dp))
    }

    @Test
    fun keepFixedSizeForNarrowOrShortPanes() {
        assertEquals(BannerMode.Fixed, bannerMode(320.dp, 480.dp))
        assertEquals(BannerMode.Fixed, bannerMode(359.dp, 800.dp))
        assertEquals(BannerMode.Fixed, bannerMode(720.dp, 679.dp))
    }

    @Test
    fun useAdaptiveSizeForPhonesAndLargerPanes() {
        assertEquals(BannerMode.Adaptive, bannerMode(360.dp, 680.dp))
        assertEquals(BannerMode.Adaptive, bannerMode(840.dp, 800.dp))
    }
}
