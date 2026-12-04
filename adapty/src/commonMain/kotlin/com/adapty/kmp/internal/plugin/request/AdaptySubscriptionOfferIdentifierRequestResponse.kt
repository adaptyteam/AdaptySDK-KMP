package com.adapty.kmp.internal.plugin.request

import com.adapty.kmp.models.AdaptySubscriptionOfferIdentifier
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AdaptySubscriptionOfferIdentifierRequestResponse(
    @SerialName("id")
    val id: String? = null,

    @SerialName("type")
    val type: String
)

internal fun AdaptySubscriptionOfferIdentifierRequestResponse.asAdaptySubscriptionOfferIdentifier(): AdaptySubscriptionOfferIdentifier {
    return AdaptySubscriptionOfferIdentifier(
        id = id,
        type = type.asAdaptySubscriptionOfferType(),
        wireType = type
    )
}

internal fun AdaptySubscriptionOfferIdentifier.asAdaptySubscriptionOfferIdentifierRequest(): AdaptySubscriptionOfferIdentifierRequestResponse {
    return AdaptySubscriptionOfferIdentifierRequestResponse(
        id = id,
        type = wireType ?: type.wireValue
    )
}
