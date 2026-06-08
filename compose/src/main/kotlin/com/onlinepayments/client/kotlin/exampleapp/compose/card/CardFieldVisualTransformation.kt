/*
 * Do not remove or alter the notices in this preamble.
 *
 * This software is owned by Worldline and may not be be altered, copied, reproduced, republished, uploaded, posted, transmitted or distributed in any way, without the prior written consent of Worldline.
 *
 * Copyright © 2026 Worldline and/or its affiliates.
 *
 * All rights reserved. License grant and user rights and obligations according to the applicable license agreement.
 *
 * Please contact Worldline for questions regarding license and user rights.
 */

package com.onlinepayments.client.kotlin.exampleapp.compose.card

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.onlinepayments.sdk.client.android.infrastructure.utils.StringFormatter

/**
 * VisualTransformation that applies the masking to a cardField when necessary.
 *  example masking are:
 *  cardNumber: 1234 1234 1234 1234 {{9999 9999 9999 9999}}
 *  expiryDate: 11/11 {{99/99}}
 */
class CardFieldVisualTransformation(private val mask: String?) : VisualTransformation {

    val maskChar: String =
        mask?.firstOrNull { !excludedMaskChar.contains(it.toString()) }.toString()

    private fun creditCardOffsetTranslator(cardValue: String): OffsetMapping {
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return (cardValue.count { it.toString() == maskChar }) + offset
            }

            override fun transformedToOriginal(offset: Int): Int {
                val position = offset - (cardValue.count { it.toString() == maskChar })
                return if (position < 0) 0 else position
            }
        }
        return offsetMapping
    }

    override fun filter(text: AnnotatedString): TransformedText {
        return mask?.let {
            val formatResult =
                StringFormatter.applyMask(it, text.text, text.text, 0, 0, text.text.length)
            val output = formatResult?.formattedResult ?: text.text
            TransformedText(AnnotatedString(output), creditCardOffsetTranslator(output))
        } ?: TransformedText(text, OffsetMapping.Identity)
    }

    private companion object {
        val excludedMaskChar = listOf("{", "}", "9")
    }
}
