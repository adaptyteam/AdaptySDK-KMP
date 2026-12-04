package com.adapty.kmp.internal.plugin.response

import com.adapty.kmp.internal.logger
import com.adapty.kmp.internal.utils.stringOrNull
import com.adapty.kmp.models.AdaptyPurchaseResult
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement

@Serializable(with = AdaptyPurchaseResultResponseSerializer::class)
internal sealed class AdaptyPurchaseResultResponse {
    @Serializable
    data object Pending : AdaptyPurchaseResultResponse()

    @Serializable
    data object UserCancelled : AdaptyPurchaseResultResponse()

    @Serializable
    data class Success(
        @SerialName("profile") val profile: AdaptyProfileResponse,
        @SerialName("apple_jws_transaction") val appleJwsTransaction: String? = null,
        @SerialName("google_purchase_token") val googlePurchaseToken: String? = null
    ) : AdaptyPurchaseResultResponse()
}

/** A purchase result type this SDK version doesn't know reads as pending. */
internal object AdaptyPurchaseResultResponseSerializer :
    JsonContentPolymorphicSerializer<AdaptyPurchaseResultResponse>(AdaptyPurchaseResultResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<AdaptyPurchaseResultResponse> =
        when (val type = element.stringOrNull("type")) {
            "pending" -> AdaptyPurchaseResultResponse.Pending.serializer()
            "user_cancelled" -> AdaptyPurchaseResultResponse.UserCancelled.serializer()
            "success" -> AdaptyPurchaseResultResponse.Success.serializer()
            else -> {
                logger.log("Adapty received a purchase result type this SDK version doesn't know, \"$type\", and reads it as pending.")
                AdaptyPurchaseResultResponse.Pending.serializer()
            }
        }
}

internal fun AdaptyPurchaseResultResponse.asAdaptyPurchaseResult(): AdaptyPurchaseResult {
    return when (this) {
        is AdaptyPurchaseResultResponse.Pending -> AdaptyPurchaseResult.Pending
        is AdaptyPurchaseResultResponse.UserCancelled -> AdaptyPurchaseResult.UserCanceled
        is AdaptyPurchaseResultResponse.Success -> AdaptyPurchaseResult.Success(
            profile = profile.asAdaptyProfile(),
            appleJwsTransaction = appleJwsTransaction,
            googlePurchaseToken = googlePurchaseToken
        )
    }
}
