package com.adapty.kmp.internal.plugin.response

import com.adapty.kmp.internal.logger
import com.adapty.kmp.internal.utils.convertJsonToMapOfAny
import com.adapty.kmp.internal.utils.parseAdaptyDateTimeToLocalDateTime
import com.adapty.kmp.internal.utils.stringOrNull
import com.adapty.kmp.models.AdaptyInstallationDetails
import com.adapty.kmp.models.AdaptyInstallationStatus
import com.adapty.kmp.models.AdaptyInstallationStatusDetermined
import com.adapty.kmp.models.AdaptyInstallationStatusNotAvailable
import com.adapty.kmp.models.AdaptyInstallationStatusNotDetermined
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement

@Serializable(with = AdaptyGetCurrentInstallationStatusResponseSerializer::class)
internal sealed interface AdaptyGetCurrentInstallationStatusResponse {

    @Serializable
    data object NotAvailable : AdaptyGetCurrentInstallationStatusResponse

    @Serializable
    data object NotDetermined : AdaptyGetCurrentInstallationStatusResponse

    @Serializable
    data class Determined(@SerialName("details") val details: AdaptyInstallationDetailsResponse) :
        AdaptyGetCurrentInstallationStatusResponse
}

/** An installation status this SDK version doesn't know reads as not determined. */
internal object AdaptyGetCurrentInstallationStatusResponseSerializer :
    JsonContentPolymorphicSerializer<AdaptyGetCurrentInstallationStatusResponse>(AdaptyGetCurrentInstallationStatusResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<AdaptyGetCurrentInstallationStatusResponse> =
        when (val status = element.stringOrNull("status")) {
            "not_available" -> AdaptyGetCurrentInstallationStatusResponse.NotAvailable.serializer()
            "not_determined" -> AdaptyGetCurrentInstallationStatusResponse.NotDetermined.serializer()
            "determined" -> AdaptyGetCurrentInstallationStatusResponse.Determined.serializer()
            else -> {
                logger.log("Adapty received an installation status this SDK version doesn't know, \"$status\", and reads it as not determined.")
                AdaptyGetCurrentInstallationStatusResponse.NotDetermined.serializer()
            }
        }
}

@Serializable
internal data class AdaptyInstallationDetailsResponse(
    @SerialName("install_id")
    val installId: String? = null,

    @SerialName("install_time")
    val installTime: String,

    @SerialName("app_launch_count")
    val appLaunchCount: Int,

    @SerialName("payload")
    val payload: String? = null
)

internal fun AdaptyInstallationDetailsResponse.asAdaptyInstallationDetails(): AdaptyInstallationDetails {
    val payloadData = payload?.let {
        AdaptyInstallationDetails.Payload(
            jsonString = it,
            dataMap = it.convertJsonToMapOfAny()
        )
    }
    return AdaptyInstallationDetails(
        installId = installId,
        installTime = installTime.parseAdaptyDateTimeToLocalDateTime(),
        appLaunchCount = appLaunchCount,
        payload = payloadData
    )
}


internal fun AdaptyGetCurrentInstallationStatusResponse.asAdaptyInstallationStatus(): AdaptyInstallationStatus {
    return when (this) {
        is AdaptyGetCurrentInstallationStatusResponse.Determined -> AdaptyInstallationStatusDetermined(
            details = details.asAdaptyInstallationDetails()
        )

        AdaptyGetCurrentInstallationStatusResponse.NotAvailable -> AdaptyInstallationStatusNotAvailable
        AdaptyGetCurrentInstallationStatusResponse.NotDetermined -> AdaptyInstallationStatusNotDetermined
    }


}