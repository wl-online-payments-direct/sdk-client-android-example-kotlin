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

/**
 * Enum class containing all payment screens.
 * This class can be used to navigate and to assign a navigation icon
 */
enum class PaymentScreen(val route: String) {
    CONFIGURATION("configuration"),
    PRODUCT("product"),
    CARD("card"),
    RESULT("result")
}
