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

package com.onlinepayments.client.kotlin.exampleapp.compose.configuration

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlinepayments.client.kotlin.exampleapp.compose.components.IsValid
import com.onlinepayments.client.kotlin.exampleapp.compose.components.OutlinedTextFieldWithError
import com.onlinepayments.client.kotlin.exampleapp.compose.components.TextFieldState
import com.onlinepayments.client.kotlin.exampleapp.compose.extensions.convertToString

@Composable
fun ConfigurationTextField(
    modifier: Modifier = Modifier,
    textFieldState: TextFieldState = remember { ConfigurationTextFieldState() },
    onTrailingIconClicked: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextFieldWithError(
        value = textFieldState.text,
        onValueChange = {
            textFieldState.text = it
            textFieldState.displayError =
                textFieldState.liveValidating && textFieldState.isValid is IsValid.No
        },
        modifier = modifier
            .padding(vertical = 4.dp)
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                if (!textFieldState.liveValidating && focusState.isFocused) {
                    textFieldState.displayError = false
                }
            },
        enabled = textFieldState.enabled,
        label = {
            Text(text = textFieldState.label.convertToString())
        },
        trailingIcon = {
            IconButton(onClick = { onTrailingIconClicked() }) {
                Icon(imageVector = Icons.Outlined.Info, null)
            }
        },
        error = {
            if (textFieldState.displayError) {
                Text(
                    text = textFieldState.getError()?.convertToString() ?: "",
                    color = MaterialTheme.colors.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                )
            }
        },
        isError = textFieldState.displayError,
        keyboardOptions = textFieldState.keyboardOptions,
        keyboardActions = KeyboardActions(
            onNext = {
                focusManager.moveFocus(FocusDirection.Down)
            },
            onDone = {
                focusManager.clearFocus()
            }
        )
    )
}
