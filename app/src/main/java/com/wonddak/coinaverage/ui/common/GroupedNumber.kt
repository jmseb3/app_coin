package com.wonddak.coinaverage.ui.common

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

// Only the displayed integer part changes. The editor and Room keep the original digits.
internal object GroupedNumber : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val end = raw.indexOf('.').takeIf { it >= 0 } ?: raw.length
        if (end <= 3 || raw.take(end).any { it !in '0'..'9' }) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val forward = IntArray(raw.length + 1)
        val reverse = IntArray(raw.length + (end - 1) / 3 + 1)
        val display = buildString {
            raw.forEachIndexed { index, char ->
                if (index in 1 until end && (end - index) % 3 == 0) {
                    append(',')
                    reverse[length] = index
                }
                append(char)
                forward[index + 1] = length
                reverse[length] = index + 1
            }
        }
        return TransformedText(AnnotatedString(display), object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = forward[offset]
            override fun transformedToOriginal(offset: Int) = reverse[offset]
        })
    }
}
