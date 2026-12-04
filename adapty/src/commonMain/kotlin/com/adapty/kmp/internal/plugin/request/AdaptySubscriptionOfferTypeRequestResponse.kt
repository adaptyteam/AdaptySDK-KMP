package com.adapty.kmp.internal.plugin.request

import com.adapty.kmp.models.AdaptySubscriptionOfferType

/**
 * An offer type this SDK version doesn't know reads as [AdaptySubscriptionOfferType.INTRODUCTORY];
 * the identifier keeps the wire value so it goes back to native as it arrived.
 */
internal fun String.asAdaptySubscriptionOfferType(): AdaptySubscriptionOfferType {
    return when (this) {
        "introductory" -> AdaptySubscriptionOfferType.INTRODUCTORY
        "promotional" -> AdaptySubscriptionOfferType.PROMOTIONAL
        "win_back" -> AdaptySubscriptionOfferType.WINBACK
        "code" -> AdaptySubscriptionOfferType.CODE
        else -> AdaptySubscriptionOfferType.INTRODUCTORY
    }
}

internal val AdaptySubscriptionOfferType.wireValue: String
    get() = when (this) {
        AdaptySubscriptionOfferType.INTRODUCTORY -> "introductory"
        AdaptySubscriptionOfferType.PROMOTIONAL -> "promotional"
        AdaptySubscriptionOfferType.WINBACK -> "win_back"
        AdaptySubscriptionOfferType.CODE -> "code"
    }
