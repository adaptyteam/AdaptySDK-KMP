package com.adapty.kmp.internal.plugin.response

import com.adapty.kmp.models.AdaptyRenewalType

/** Only Android sends a renewal type; a missing or unknown one reads as [AdaptyRenewalType.AUTORENEWABLE]. */
internal fun String?.asAdaptyRenewalType(): AdaptyRenewalType {
    return when (this) {
        "prepaid" -> AdaptyRenewalType.PREPAID
        else -> AdaptyRenewalType.AUTORENEWABLE
    }
}
