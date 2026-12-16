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

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.onlinepayments.client.kotlin.exampleapp.common.utils.Constants.CARD_NUMBER
import com.onlinepayments.client.kotlin.exampleapp.common.utils.StringProvider
import com.onlinepayments.client.kotlin.exampleapp.compose.components.TextFieldState
import com.onlinepayments.sdk.client.android.domain.accountOnFile.AccountOnFile
import com.onlinepayments.sdk.client.android.domain.paymentProduct.productField.PaymentProductField
import com.onlinepayments.sdk.client.android.domain.validation.ValidationErrorMessage
import com.onlinepayments.sdk.client.android.domain.validation.rules.ValidationRuleLength
import com.onlinepayments.sdk.client.android.domain.validation.rules.ValidationRuleRegex

class CardScreenViewModel(application: Application) : AndroidViewModel(application) {

    var cardFields by mutableStateOf(CardFields())
        private set

    private var isAccountOnFileDataLoaded = false

    private var accountOnFile: AccountOnFile? = null

    /**
     * When the payment product fields properties change.
     * Update the card fields with the new properties values.
     */
    fun updateFields(
        paymentProductId: String,
        paymentProductFields: List<PaymentProductField>,
        logoUrl: String?,
        accountOnFile: AccountOnFile?,
        context: Context
    ) {
        this.accountOnFile = accountOnFile

        paymentProductFields.forEach { paymentProductField ->
            var validationRuleLength: ValidationRuleLength? = null

            for (validationRule in paymentProductField.dataRestrictions.validationRules) {
                validationRuleLength = validationRule as? ValidationRuleLength
            }

            when (paymentProductField.id) {
                cardFields.cardNumberField.id -> {
                    updateCardNumberField(
                        logoUrl,
                        accountOnFile,
                        paymentProductId,
                        paymentProductField,
                        validationRuleLength,
                        context
                    )
                }

                cardFields.expiryDateField.id -> {
                    updateExpiryDateField(
                        accountOnFile,
                        paymentProductId,
                        paymentProductField,
                        validationRuleLength,
                        context
                    )
                }

                cardFields.securityNumberField.id -> {
                    updateSecurityNumberField(
                        accountOnFile,
                        paymentProductId,
                        paymentProductField,
                        validationRuleLength,
                        context
                    )
                }

                cardFields.cardHolderField.id -> {
                    updateCardHolderField(
                        accountOnFile,
                        paymentProductId,
                        paymentProductField,
                        context
                    )
                }
            }
        }

        if (accountOnFile != null && !isAccountOnFileDataLoaded) isAccountOnFileDataLoaded = true
    }

    private fun updateCardNumberField(
        logoUrl: String?,
        accountOnFile: AccountOnFile?,
        paymentProductId: String,
        paymentProductField: PaymentProductField,
        validationRuleLength: ValidationRuleLength?,
        context: Context
    ) {
        cardFields.cardNumberField.apply {
            label = StringProvider.getPaymentProductFieldPlaceholderText(
                paymentProductId,
                paymentProductField.id,
                context
            )
            mask = paymentProductField.displayHints.mask
            maxSize = validationRuleLength?.getMaxLength() ?: Int.MAX_VALUE
            trailingImageUrl = logoUrl
            this.paymentProductField = paymentProductField
        }

        accountOnFile?.let {
            accountOnFileAttributes(
                accountOnFile,
                paymentProductField.id,
                cardFields.cardNumberField
            )
        }
    }

    private fun updateExpiryDateField(
        accountOnFile: AccountOnFile?,
        paymentProductId: String,
        paymentProductField: PaymentProductField,
        validationRuleLength: ValidationRuleLength?,
        context: Context
    ) {
        // Check if the field validates against a full year format (e.g., 12/2035)
        val hasFullYearFormat = paymentProductField.dataRestrictions.validationRules
            .filterIsInstance<ValidationRuleRegex>()
            .any { it.pattern.toRegex().matches("122035") }

        val suffix = if (hasFullYearFormat) "_full" else ""

        cardFields.expiryDateField.apply {
            label = StringProvider.getPaymentProductFieldPlaceholderText(
                paymentProductId,
                paymentProductField.id,
                suffix,
                context
            )
            mask = paymentProductField.displayHints.mask
            maxSize = validationRuleLength?.getMaxLength() ?: Int.MAX_VALUE
            this.paymentProductField = paymentProductField
        }

        if (accountOnFile != null && !isAccountOnFileDataLoaded) {
            accountOnFileAttributes(
                accountOnFile,
                paymentProductField.id,
                cardFields.expiryDateField
            )
        }
    }

    private fun updateSecurityNumberField(
        accountOnFile: AccountOnFile?,
        paymentProductId: String,
        paymentProductField: PaymentProductField,
        validationRuleLength: ValidationRuleLength?,
        context: Context
    ) {
        cardFields.securityNumberField.apply {
            label = StringProvider.getPaymentProductFieldPlaceholderText(
                paymentProductId,
                paymentProductField.id,
                context
            )
            mask = paymentProductField.displayHints.mask
            maxSize = validationRuleLength?.getMaxLength() ?: Int.MAX_VALUE
            tooltipText = paymentProductField.displayHints.tooltipLabel ?: ""
            this.paymentProductField = paymentProductField
        }

        if (accountOnFile != null && !isAccountOnFileDataLoaded) {
            accountOnFileAttributes(
                accountOnFile,
                paymentProductField.id,
                cardFields.securityNumberField
            )
        }
    }

    private fun updateCardHolderField(
        accountOnFile: AccountOnFile?,
        paymentProductId: String,
        paymentProductField: PaymentProductField,
        context: Context
    ) {
        cardFields.cardHolderField.apply {
            label = StringProvider.getPaymentProductFieldPlaceholderText(
                paymentProductId,
                paymentProductField.id,
                context
            )
            this.paymentProductField = paymentProductField
        }
        if (accountOnFile != null && !isAccountOnFileDataLoaded) {
            accountOnFileAttributes(
                accountOnFile,
                paymentProductField.id,
                cardFields.cardHolderField
            )
        }
    }

    /**
     * Update field errors after modification in one of the fields.
     */
    fun setFieldErrors(fieldErrors: List<ValidationErrorMessage>) {
        cardFields.cardNumberField.networkErrorMessage = ""
        cardFields.expiryDateField.networkErrorMessage = ""
        cardFields.securityNumberField.networkErrorMessage = ""
        cardFields.cardHolderField.networkErrorMessage = ""
        fieldErrors.forEach { validationErrorMessage ->
            val errorMessage = validationErrorMessage.errorMessage

            when (validationErrorMessage.paymentProductFieldId) {
                cardFields.cardNumberField.id -> {
                    cardFields.cardNumberField.networkErrorMessage = errorMessage
                }

                cardFields.expiryDateField.id -> {
                    cardFields.expiryDateField.networkErrorMessage = errorMessage
                }

                cardFields.securityNumberField.id -> {
                    cardFields.securityNumberField.networkErrorMessage = errorMessage
                }

                cardFields.cardHolderField.id -> {
                    cardFields.cardHolderField.networkErrorMessage = errorMessage
                }
            }
        }
    }

    /**
     * Disable/Enable all fields
     */
    fun cardFieldsEnabled(enabled: Boolean) {
        cardFields.apply {
            cardNumberField.enabled = enabled && isFieldWritable(cardNumberField.id)
            expiryDateField.enabled = enabled && isFieldWritable(expiryDateField.id)
            securityNumberField.enabled = enabled && isFieldWritable(securityNumberField.id)
            cardHolderField.enabled = enabled && isFieldWritable(cardHolderField.id)
        }
    }

    private fun accountOnFileAttributes(
        accountOnFile: AccountOnFile,
        paymentProductFieldId: String,
        textFieldState: TextFieldState
    ) {
        cardFields.rememberCardField.visible.value = false

        textFieldState.text = if (paymentProductFieldId == CARD_NUMBER) {
            accountOnFile.label?.let { label ->
                cardFields.cardNumberField.mask = label.replace("9", "*")
            }
            accountOnFile.label ?: ""
        } else {
            accountOnFile.getValue(paymentProductFieldId) ?: ""
        }

        textFieldState.enabled = isFieldWritable(paymentProductFieldId)
    }

    private fun isFieldWritable(paymentProductFieldId: String): Boolean {
        val accountOnFile = accountOnFile ?: return true

        // CARD_NUMBER field should always be disabled for AccountOnFile
        return paymentProductFieldId != CARD_NUMBER && accountOnFile.isWritable(paymentProductFieldId)
    }
}
