package com.adapty.kmp.internal.plugin.response

import com.adapty.kmp.models.AdaptyRefundPreference
import com.adapty.kmp.models.AdaptyRefundSaverSettings
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AdaptyRefundSaverSettingsResponse(
    @SerialName("collecting_refund_data_consent")
    val collectingRefundDataConsent: Boolean? = null,

    @SerialName("collecting_refund_data_default")
    val collectingRefundDataDefault: Boolean,

    @SerialName("refund_preference")
    val refundPreference: String,
)

internal fun AdaptyRefundSaverSettingsResponse.asAdaptyRefundSaverSettings(): AdaptyRefundSaverSettings =
    AdaptyRefundSaverSettings(
        collectingRefundDataConsent = collectingRefundDataConsent,
        appDefaultCollectingRefundDataConsent = collectingRefundDataDefault,
        refundPreference = AdaptyRefundPreference(refundPreference),
    )
