package com.wonddak.coinaverage.ui

import androidx.compose.ui.text.AnnotatedString
import com.wonddak.coinaverage.ui.common.GroupedNumber
import org.junit.Assert.assertEquals
import org.junit.Test

class GroupedNumberTest {
    @Test fun separatorsPreserveDecimalDigitsAndCursorPositions() {
        val raw = "1234567.00001234"
        val result = GroupedNumber.filter(AnnotatedString(raw))
        assertEquals("1,234,567.00001234", result.text.text)
        with(result.offsetMapping) {
            for (offset in 0..raw.length) {
                assertEquals(offset, transformedToOriginal(originalToTransformed(offset)))
            }
            assertEquals(1, transformedToOriginal(2))
        }
    }
}
