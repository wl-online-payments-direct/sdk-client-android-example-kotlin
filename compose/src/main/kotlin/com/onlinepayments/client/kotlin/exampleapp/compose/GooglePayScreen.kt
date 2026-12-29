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

package com.onlinepayments.client.kotlin.exampleapp.compose

import android.widget.FrameLayout
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavHostController
import com.onlinepayments.client.kotlin.exampleapp.common.PaymentSharedViewModel
import com.onlinepayments.client.kotlin.exampleapp.common.R
import com.onlinepayments.client.kotlin.exampleapp.common.googlepay.GooglePayPaymentViewModel
import com.onlinepayments.client.kotlin.exampleapp.common.utils.PaymentScreen
import com.onlinepayments.client.kotlin.exampleapp.common.utils.Status
import com.onlinepayments.client.kotlin.exampleapp.compose.components.ProgressIndicator
import com.onlinepayments.sdk.client.android.domain.paymentRequest.EncryptedRequest
import com.onlinepayments.sdk.client.android.facade.googlePay.GooglePayComponent
import java.math.BigDecimal
import java.util.Currency

const val GOOGLE_PAY_ROUTE = "googlePay"

/**
 * Google Pay screen: the amount and the Google Pay button (mount).
 */
@Composable
fun GooglePayScreen(
    navController: NavHostController,
    paymentSharedViewModel: PaymentSharedViewModel,
    googlePayViewModel: GooglePayPaymentViewModel,
    googlePay: GooglePayComponent
) {
    val context = LocalContext.current
    val paymentContext = paymentSharedViewModel.paymentContext
    val productStatus by googlePayViewModel.paymentProductStatus.observeAsState(Status.None)
    val encryptedStatus by googlePayViewModel.encryptedPaymentRequestStatus.observeAsState(Status.None)
    val container = remember { FrameLayout(context) }
    var productRequested by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!productRequested) {
            productRequested = true
            googlePayViewModel.encryptedPaymentRequestStatus.value = Status.None
            googlePayViewModel.paymentProductStatus.value = Status.Loading
            googlePayViewModel.setSdk(paymentSharedViewModel.sdk)
            googlePayViewModel.getGooglePayPaymentProductDetails(paymentContext)
        }
    }

    LaunchedEffect(productStatus) {
        when (val status = productStatus) {
            is Status.Success -> googlePay.mount(container, paymentContext)
            is Status.ApiError -> paymentSharedViewModel.globalErrorMessage.value = status.apiError.message
            is Status.Failed -> paymentSharedViewModel.globalErrorMessage.value = status.throwable.message
            else -> Unit
        }
    }

    LaunchedEffect(encryptedStatus) {
        when (val status = encryptedStatus) {
            is Status.Success -> {
                val encryptedFieldsData = (status.data as EncryptedRequest).encryptedCustomerInput
                googlePayViewModel.encryptedPaymentRequestStatus.value = Status.None
                navController.navigate("${PaymentScreen.RESULT.route}/$encryptedFieldsData") {
                    popUpTo(PaymentScreen.CONFIGURATION.route)
                }
            }
            is Status.ApiError -> paymentSharedViewModel.globalErrorMessage.value = status.apiError.message
            is Status.Failed -> paymentSharedViewModel.globalErrorMessage.value = status.throwable.message
            else -> Unit
        }
    }

    val amountOfMoney = paymentContext.amountOfMoney
    val fractionDigits = runCatching {
        Currency.getInstance(amountOfMoney.currencyCode).defaultFractionDigits.coerceAtLeast(0)
    }.getOrDefault(2)
    val amount = BigDecimal.valueOf(amountOfMoney.amount ?: 0L, fractionDigits).toPlainString()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Google Pay", style = MaterialTheme.typography.h6)
        Text(
            text = stringResource(id = R.string.google_pay_amount_to_pay, "$amount ${amountOfMoney.currencyCode}"),
            style = MaterialTheme.typography.body1,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )

        if (productStatus is Status.Loading) {
            ProgressIndicator()
        }

        AndroidView(factory = { container }, modifier = Modifier.fillMaxWidth())
    }
}
