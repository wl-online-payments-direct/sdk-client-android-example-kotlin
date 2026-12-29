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

package com.onlinepayments.client.kotlin.exampleapp.common.googlepay

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.onlinepayments.client.kotlin.exampleapp.common.utils.Constants
import com.onlinepayments.client.kotlin.exampleapp.common.utils.Status
import com.onlinepayments.sdk.client.android.domain.PaymentContext
import com.onlinepayments.sdk.client.android.domain.exceptions.EncryptionException
import com.onlinepayments.sdk.client.android.domain.exceptions.ResponseException
import com.onlinepayments.sdk.client.android.domain.paymentRequest.PaymentRequest
import com.onlinepayments.sdk.client.android.facade.OnlinePaymentsSdk
import kotlinx.coroutines.launch

/**
 * ViewModel for retrieving Google Pay payment product and preparing Google Pay payment request
 */
class GooglePayPaymentViewModel(application: Application) : AndroidViewModel(application) {
    private var sdk: OnlinePaymentsSdk? = null
    val paymentProductStatus = MutableLiveData<Status>()
    val encryptedPaymentRequestStatus = MutableLiveData<Status>()
    lateinit var paymentRequest: PaymentRequest

    // With onPaymentAuthorized the token arrives there, not in onPaymentSuccess. Kept here to survive a rotation.
    var authorizedToken: String? = null

    fun setSdk(sdk: OnlinePaymentsSdk) {
        this.sdk = sdk
    }

    fun getGooglePayPaymentProductDetails(paymentContext: PaymentContext) {
        viewModelScope.launch {
            try {
                val paymentProduct =
                    sdk!!.getPaymentProduct(Constants.GOOGLE_PAY_PRODUCT_ID, paymentContext)
                paymentRequest = PaymentRequest(paymentProduct)
                paymentProductStatus.postValue(Status.Success(paymentProduct))
            } catch (e: ResponseException) {
                val error = e.apiError
                if (error.errors != null) {
                    paymentProductStatus.postValue(Status.ApiError(e))
                } else {
                    paymentProductStatus.postValue(Status.Failed(Exception("Unknown API error")))
                }
            } catch (e: Throwable) {
                paymentProductStatus.postValue(Status.Failed(e))
            }
        }
    }

    fun encryptGooglePayPayment() {
        viewModelScope.launch {
            try {
                val preparedPaymentRequest = sdk?.encryptPaymentRequest(paymentRequest)
                encryptedPaymentRequestStatus.postValue(Status.Success(preparedPaymentRequest))
            } catch (e: EncryptionException) {
                encryptedPaymentRequestStatus.postValue(Status.Failed(e))
            } catch (e: Exception) {
                encryptedPaymentRequestStatus.postValue(Status.Failed(e))
            }
        }
    }
}
