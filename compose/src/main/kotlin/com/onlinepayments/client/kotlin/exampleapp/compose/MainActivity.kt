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

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.onlinepayments.client.kotlin.exampleapp.common.PaymentSharedViewModel
import com.onlinepayments.client.kotlin.exampleapp.common.R
import com.onlinepayments.client.kotlin.exampleapp.common.googlepay.GooglePayPaymentViewModel
import com.onlinepayments.sdk.client.android.domain.exceptions.GooglePayException
import com.onlinepayments.sdk.client.android.domain.exceptions.SdkException
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayAddressFormat
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayAuthorizationResult
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayBillingAddressConfig
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayButtonOptions
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayButtonSize
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayButtonTheme
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayButtonType
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayConfig
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayDisplayItem
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayDisplayItemType
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayPaymentDataUpdate
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayPaymentResult
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayShippingConfig
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayShippingOption
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePaySheetError
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePaySheetErrorReason
import com.onlinepayments.sdk.client.android.domain.googlePay.GooglePayTotalStatus
import com.onlinepayments.sdk.client.android.facade.OnlinePaymentsSdk
import com.onlinepayments.sdk.client.android.facade.googlePay.GooglePayComponent
import com.onlinepayments.sdk.client.android.facade.listeners.GooglePayEventListener
import com.onlinepayments.sdk.client.android.facade.listeners.GooglePayPaymentSheetCallbacks

/**
 * The Google Pay component belongs to the Activity: it is created once for each SDK session, when the Google Pay
 * screen is shown, and the screen only calls mount.
 */
class MainActivity : ComponentActivity() {

    private val paymentGooglePayViewModel: GooglePayPaymentViewModel by viewModels()
    private val paymentSharedViewModel: PaymentSharedViewModel by viewModels()

    private var googlePay: GooglePayComponent? = null
    private var googlePaySdk: OnlinePaymentsSdk? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ComposeApp(
                paymentSharedViewModel,
                paymentGooglePayViewModel,
                getGooglePay = { getGooglePay() }
            )
        }
    }

    private fun getGooglePay(): GooglePayComponent {
        val sdk = paymentSharedViewModel.sdk

        googlePay?.takeIf { googlePaySdk === sdk }?.let { return it }

        return sdk.googlePay(
            this,
            createGooglePayConfig(),
            createGooglePayEventListener(),
            createPaymentSheetCallbacks()
        ).also { component ->
            googlePay = component
            googlePaySdk = sdk
        }
    }

    private fun createGooglePayConfig(): GooglePayConfig {
        val config = GooglePayConfig(
            paymentSharedViewModel.googlePayConfiguration.merchantId,
            paymentSharedViewModel.googlePayConfiguration.merchantName
        )

        val amount = paymentSharedViewModel.paymentContext.amountOfMoney.amount ?: 0L

        config.button = GooglePayButtonOptions(
            type = GooglePayButtonType.BUY,
            theme = GooglePayButtonTheme.DARK,
            cornerRadius = 24,
            size = GooglePayButtonSize.MATCH_PARENT
        )
        config.emailRequired = true
        config.billingAddress = GooglePayBillingAddressConfig(format = GooglePayAddressFormat.FULL, phoneNumberRequired = true)
        config.shipping = GooglePayShippingConfig(
            phoneNumberRequired = true,
            options = EUROPE_SHIPPING_OPTIONS,
            defaultSelectedOptionId = STANDARD_SHIPPING_ID
        )
        config.displayItems = listOf(GooglePayDisplayItem("Subtotal", GooglePayDisplayItemType.SUBTOTAL, amount))
        config.totalLabel = "Total"
        config.totalStatus = GooglePayTotalStatus.ESTIMATED

        return config
    }

    private fun createGooglePayEventListener(): GooglePayEventListener {
        return object : GooglePayEventListener {
            override fun onPaymentSuccess(result: GooglePayPaymentResult) {
                // With onPaymentAuthorized the token arrives there, not in onPaymentSuccess.
                val token = result.encryptedPaymentData ?: paymentGooglePayViewModel.authorizedToken

                if (token == null) {
                    paymentSharedViewModel.globalErrorMessage.value = "Google Pay error: no payment token"
                    return
                }

                handleGooglePaySuccess(token)
            }

            override fun onPaymentCancel() {
                // The customer closed the payment sheet; the Google Pay button stays available.
            }

            override fun onPaymentError(exception: SdkException) {
                // Google Pay is not available for this customer on this device, or not set up for the merchant.
                val isNotAvailable = (exception as? GooglePayException)?.reason == GooglePayException.REASON_NOT_AVAILABLE
                paymentSharedViewModel.globalErrorMessage.value =
                    if (isNotAvailable) getString(R.string.google_pay_not_available) else "Google Pay error: ${exception.message}"
            }
        }
    }

    private fun createPaymentSheetCallbacks(): GooglePayPaymentSheetCallbacks {
        val amount = paymentSharedViewModel.paymentContext.amountOfMoney.amount ?: 0L

        return GooglePayPaymentSheetCallbacks(
            onPaymentAuthorized = { payment, completion ->
                // Keep the token for onPaymentSuccess; a real shop would authorize the payment here.
                paymentGooglePayViewModel.authorizedToken = payment.encryptedPaymentData
                completion.complete(GooglePayAuthorizationResult.success())
            },
            onPaymentDataChanged = { change, completion ->
                val country = change.shippingAddress?.countryCode.orEmpty()

                val (options, costs) = when (country) {
                    in EUROPE_COUNTRY_CODES -> EUROPE_SHIPPING_OPTIONS to EUROPE_SHIPPING_COSTS
                    "US" -> US_SHIPPING_OPTIONS to US_SHIPPING_COSTS
                    else -> null to null
                }

                if (options == null || costs == null) {
                    completion.complete(
                        GooglePayPaymentDataUpdate(
                            error = GooglePaySheetError(
                                GooglePaySheetErrorReason.SHIPPING_ADDRESS_UNSERVICEABLE,
                                "We do not ship to $country."
                            )
                        )
                    )
                } else {
                    val selectedOptionId = change.shippingOptionId?.takeIf { id -> options.any { it.id == id } }
                        ?: options.first().id
                    val shippingCost = costs.getValue(selectedOptionId)

                    completion.complete(
                        GooglePayPaymentDataUpdate(
                            total = amount + shippingCost,
                            totalStatus = GooglePayTotalStatus.FINAL,
                            displayItems = listOf(
                                GooglePayDisplayItem("Subtotal", GooglePayDisplayItemType.SUBTOTAL, amount),
                                GooglePayDisplayItem("Shipping", GooglePayDisplayItemType.SHIPPING_OPTION, shippingCost)
                            ),
                            shippingOptions = options
                        )
                    )
                }
            }
        )
    }

    /**
     * Puts the Google Pay token in the payment request and encrypts it (Create Payment option 2).
     */
    private fun handleGooglePaySuccess(token: String) {
        paymentGooglePayViewModel.paymentRequest.getField(GOOGLE_PAY_TOKEN_FIELD_ID).setValue(token)
        paymentGooglePayViewModel.encryptGooglePayPayment()
    }

    companion object {
        private const val GOOGLE_PAY_TOKEN_FIELD_ID = "encryptedPaymentData"

        private const val STANDARD_SHIPPING_ID = "standard"
        private const val EXPRESS_SHIPPING_ID = "express"
        private const val PICKUP_SHIPPING_ID = "pickup"

        private val EUROPE_COUNTRY_CODES = setOf("AT", "BE", "CZ", "DE", "ES", "FR", "IT", "NL", "PL", "RS")

        private val EUROPE_SHIPPING_OPTIONS = listOf(
            GooglePayShippingOption(STANDARD_SHIPPING_ID, "Standard", "3-5 days"),
            GooglePayShippingOption(EXPRESS_SHIPPING_ID, "Express", "Tomorrow"),
            GooglePayShippingOption(PICKUP_SHIPPING_ID, "Pickup", "In the shop")
        )
        private val EUROPE_SHIPPING_COSTS = mapOf(
            STANDARD_SHIPPING_ID to 300L,
            EXPRESS_SHIPPING_ID to 800L,
            PICKUP_SHIPPING_ID to 0L
        )

        private val US_SHIPPING_OPTIONS = listOf(
            GooglePayShippingOption(STANDARD_SHIPPING_ID, "Standard (USA)", "7-10 days"),
            GooglePayShippingOption(EXPRESS_SHIPPING_ID, "Express (USA)", "2-3 days")
        )
        private val US_SHIPPING_COSTS = mapOf(
            STANDARD_SHIPPING_ID to 1000L,
            EXPRESS_SHIPPING_ID to 2500L
        )
    }
}
