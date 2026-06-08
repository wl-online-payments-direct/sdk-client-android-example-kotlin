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

package com.onlinepayments.client.kotlin.exampleapp.common.utils

import com.onlinepayments.sdk.client.android.domain.validation.ValidationErrorMessage

/**
 * An example for how to store the result of a form validation.
 */
sealed class FormValidationResult {
    data class Invalid(val exceptions: List<Exception>?) : FormValidationResult()
    data class InvalidWithValidationErrorMessages(val errorMessages: List<ValidationErrorMessage>) :
        FormValidationResult()

    data object Valid : FormValidationResult()
    data object NotValidated : FormValidationResult()
}
