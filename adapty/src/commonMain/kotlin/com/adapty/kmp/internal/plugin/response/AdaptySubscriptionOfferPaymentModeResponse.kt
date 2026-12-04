package com.adapty.kmp.internal.plugin.response

import com.adapty.kmp.models.AdaptySubscriptionOfferPaymentMode

/** A payment mode this SDK version doesn't know reads as [AdaptySubscriptionOfferPaymentMode.UNKNOWN]. */
internal fun String.asAdaptySubscriptionOfferPaymentMode(): AdaptySubscriptionOfferPaymentMode {
    return when (this) {
        "pay_as_you_go" -> AdaptySubscriptionOfferPaymentMode.PAY_AS_YOU_GO
        "pay_up_front" -> AdaptySubscriptionOfferPaymentMode.PAY_UP_FRONT
        "free_trial" -> AdaptySubscriptionOfferPaymentMode.FREE_TRIAL
        else -> AdaptySubscriptionOfferPaymentMode.UNKNOWN
    }
}
