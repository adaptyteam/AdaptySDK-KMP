@file:Suppress("DEPRECATION")

package com.adapty.kmp.internal.plugin.request

import com.adapty.kmp.models.AdaptyIosRefundPreference
import com.adapty.kmp.models.AdaptyRefundPreference
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AdaptyIosUpdateRefundPreferenceRequest(
    @SerialName("refund_preference")
    val refundPreference: String
)

internal fun AdaptyIosRefundPreference.asAdaptyRefundPreference(): AdaptyRefundPreference {
    return when (this) {
        AdaptyIosRefundPreference.NO_PREFERENCE -> AdaptyRefundPreference.NO_PREFERENCE
        AdaptyIosRefundPreference.GRANT -> AdaptyRefundPreference.GRANT
        AdaptyIosRefundPreference.DECLINE -> AdaptyRefundPreference.DECLINE
    }
}
