package com.example.myapplication.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.DecimalFormat

class CurrencyVisualTransformation : VisualTransformation {

    private val prefix = "Rp "
    private val decimalFormat = DecimalFormat("#,##0")

    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text

        if (originalText.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val number = originalText.toLongOrNull() ?: 0L
        val formatted = prefix + decimalFormat.format(number)

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                // Map original cursor position to transformed string position
                if (offset == 0) return prefix.length
                // Format the digits up to the offset to find where the cursor maps
                val partialNumber = originalText.take(offset).toLongOrNull() ?: 0L
                val partialFormatted = prefix + decimalFormat.format(partialNumber)
                return partialFormatted.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                // Count only digit characters up to the offset in the transformed string
                if (offset <= prefix.length) return 0
                val digitsInFormatted = formatted.take(offset).count { it.isDigit() }
                return digitsInFormatted.coerceAtMost(originalText.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
