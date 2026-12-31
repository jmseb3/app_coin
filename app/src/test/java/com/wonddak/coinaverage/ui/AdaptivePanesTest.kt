package com.wonddak.coinaverage.ui

import androidx.compose.ui.unit.LayoutDirection.Ltr
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdaptivePanesTest {
    @Test
    fun tabletShowsListOnlyBesideCalculator() {
        val tablet = paneInsets(1200.dp, 800.dp, true, false, null, null)
        assertEquals(360.dp, tablet.primary.calculateRightPadding(Ltr))
        assertEquals(840.dp, tablet.secondary!!.calculateLeftPadding(Ltr))
        assertNull(paneInsets(1200.dp, 800.dp, false, false, null, null).secondary)
        assertNull(paneInsets(720.dp, 800.dp, true, false, null, null).secondary)
    }

    @Test
    fun bookPostureExcludesHingeFromBothSides() {
        val book = paneInsets(720.dp, 800.dp, true, true, 350.dp, 370.dp)
        assertEquals(370.dp, book.primary.calculateRightPadding(Ltr))
        assertEquals(370.dp, book.secondary!!.calculateLeftPadding(Ltr))
    }

    @Test
    fun tabletopSplitsAtCreaseAndIgnoresStaleBoundsAfterResize() {
        val flip = paneInsets(380.dp, 800.dp, true, false, 390.dp, 390.dp)
        assertEquals(410.dp, flip.primary.calculateBottomPadding())
        assertEquals(390.dp, flip.secondary!!.calculateTopPadding())
        assertEquals(true, flip.short)
        assertNull(paneInsets(380.dp, 360.dp, true, false, 390.dp, 390.dp).secondary)
    }
}
