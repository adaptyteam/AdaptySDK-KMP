package com.adapty.kmp.internal.plugin.response

import com.adapty.kmp.models.AdaptyPeriodUnit

/** A period unit this SDK version doesn't know reads as [AdaptyPeriodUnit.UNKNOWN]. */
internal fun String.asAdaptyPeriodUnit(): AdaptyPeriodUnit {
    return when (this) {
        "day" -> AdaptyPeriodUnit.DAY
        "week" -> AdaptyPeriodUnit.WEEK
        "month" -> AdaptyPeriodUnit.MONTH
        "year" -> AdaptyPeriodUnit.YEAR
        else -> AdaptyPeriodUnit.UNKNOWN
    }
}
