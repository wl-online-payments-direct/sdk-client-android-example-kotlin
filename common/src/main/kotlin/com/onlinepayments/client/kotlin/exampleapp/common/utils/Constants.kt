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

object Constants {
    // GooglePay identifier
    const val GOOGLE_PAY_PRODUCT_ID = 320

    // Card payment method
    const val PAYMENT_METHOD_CARD = "card"

    // Application Identifier, used for identifying the application in network calls
    const val APPLICATION_IDENTIFIER = "OnlinePayments Android Example Application Kotlin/v1.5.0"

    // Default payment details on the configuration screen, used until the user enters other values
    const val DEFAULT_AMOUNT = "1000"
    const val DEFAULT_COUNTRY_CODE = "BE"
    const val DEFAULT_CURRENCY_CODE = "EUR"

    // Constants used for defining payment product fields
    const val CARD_NUMBER = "cardNumber"
    const val EXPIRY_DATE = "expiryDate"
    const val SECURITY_NUMBER = "cvv"
    const val CARD_HOLDER = "cardholderName"
}
