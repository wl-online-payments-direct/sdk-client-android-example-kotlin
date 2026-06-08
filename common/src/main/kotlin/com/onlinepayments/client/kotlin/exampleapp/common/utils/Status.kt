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

import com.onlinepayments.sdk.client.android.domain.exceptions.SdkException

/**
 * An example for how to store the result of async call
 */
sealed class Status {
    data class Success(val data: Any?) : Status()
    data class Failed(val throwable: Throwable) : Status()
    data class ApiError(val apiError: SdkException) : Status()
    data object Loading : Status()
    data object None : Status()
}
