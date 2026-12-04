package com.adapty.kmp.internal.plugin.response

import com.adapty.kmp.internal.utils.stringOrNull
import com.adapty.kmp.internal.utils.toMapOfAnyOrNull
import com.adapty.kmp.models.AdaptyUIAction
import com.adapty.kmp.models.AdaptyWebPresentation
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable(with = AdaptyUIActionResponseSerializer::class)
internal sealed interface AdaptyUIActionResponse {
    @Serializable
    data object Close : AdaptyUIActionResponse

    @Serializable
    data object SystemBack : AdaptyUIActionResponse

    @Serializable
    data class OpenUrl(
        val value: String,
        @SerialName("open_in")
        val openIn: String? = null,
    ) : AdaptyUIActionResponse

    @Serializable
    data class Custom(
        val value: String,
        val arguments: JsonObject? = null,
    ) : AdaptyUIActionResponse

    /** An action type this SDK version doesn't know. */
    @Serializable
    data class Unknown(val type: String? = null) : AdaptyUIActionResponse
}

internal object AdaptyUIActionResponseSerializer :
    JsonContentPolymorphicSerializer<AdaptyUIActionResponse>(AdaptyUIActionResponse::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<AdaptyUIActionResponse> =
        when (element.stringOrNull("type")) {
            "close" -> AdaptyUIActionResponse.Close.serializer()
            "system_back" -> AdaptyUIActionResponse.SystemBack.serializer()
            "open_url" -> AdaptyUIActionResponse.OpenUrl.serializer()
            "custom" -> AdaptyUIActionResponse.Custom.serializer()
            else -> AdaptyUIActionResponse.Unknown.serializer()
        }
}

internal fun AdaptyUIActionResponse.asAdaptyUIAction(): AdaptyUIAction {
    return when (this) {
        AdaptyUIActionResponse.Close -> AdaptyUIAction.CloseAction
        is AdaptyUIActionResponse.Custom -> AdaptyUIAction.CustomAction(
            action = this.value,
            arguments = this.arguments?.toMapOfAnyOrNull(),
        )
        is AdaptyUIActionResponse.OpenUrl -> AdaptyUIAction.OpenUrlAction(
            this.value,
            when (this.openIn) {
                "browser_in_app" -> AdaptyWebPresentation.IN_APP_BROWSER
                else -> AdaptyWebPresentation.EXTERNAL_BROWSER
            },
        )
        AdaptyUIActionResponse.SystemBack -> AdaptyUIAction.AndroidSystemBackAction
        is AdaptyUIActionResponse.Unknown -> AdaptyUIAction.CustomAction("Unknown action type: $type")
    }
}
