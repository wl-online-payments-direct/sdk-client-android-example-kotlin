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

import com.onlinepayments.sdk.client.android.domain.accountOnFile.AccountOnFile
import com.onlinepayments.sdk.client.android.domain.exceptions.SdkException
import com.onlinepayments.sdk.client.android.domain.paymentProduct.productField.PaymentProductField

sealed class PaymentCardUIState {
    data object Loading : PaymentCardUIState()
    data object None : PaymentCardUIState()
    class ApiError(val apiError: SdkException) : PaymentCardUIState()
    class Failed(val throwable: Throwable) : PaymentCardUIState()
    class IinFailed(val throwable: Throwable) : PaymentCardUIState()
    class Success(
        val paymentFields: List<PaymentProductField>,
        val logoUrl: String?,
        val accountOnFile: AccountOnFile?
    ) : PaymentCardUIState()
}
