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

package com.onlinepayments.client.kotlin.exampleapp.compose.extensions

import androidx.compose.ui.text.input.KeyboardType

fun String.isValidInput(keyboardType: KeyboardType): Boolean {
    if (this == "") return true
    val regex = when (keyboardType) {
        KeyboardType.Text -> "^[ -~]*\$"
        KeyboardType.Number -> "[0-9]+"
        else -> "^[ -~]*\$"
    }
    return (regex.toRegex().matches(this))
}

fun String.isTabEvent(): Boolean {
    return this == "\t"
}
