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

package com.onlinepayments.client.kotlin.exampleapp.compose.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

open class TextFieldState(
    text: String,
    keyboardOptions: KeyboardOptions,
    label: Any,
    enabled: Boolean,
    liveValidating: Boolean,
    private val validator: (String) -> IsValid = { IsValid.Unknown },
    private val errorText: (Any) -> Any = { "" }

) {
    var text: String by mutableStateOf(text)
    var keyboardOptions: KeyboardOptions by mutableStateOf(keyboardOptions)
    var label: Any by mutableStateOf(label)
    var enabled: Boolean by mutableStateOf(enabled)
    var liveValidating: Boolean by mutableStateOf(liveValidating)
    var displayError: Boolean by mutableStateOf(false)

    open val isValid: IsValid
        get() = validator(text)

    open fun getError(): Any? {
        return if (displayError) {
            isValid.errorMessage?.let { errorText(it) }
        } else {
            null
        }
    }
}

sealed class IsValid(
    val errorMessage: Any? = null
) {
    data object Yes : IsValid()
    class No(errorMessage: Any) : IsValid(errorMessage)
    data object Unknown : IsValid()
}
