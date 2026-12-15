package com.adapty.kmp.internal.plugin.request

import com.adapty.kmp.models.AdaptyUILocalizationResolver
import com.adapty.kmp.models.AdaptyUILocalizationStrategy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** `AdaptyUI.LocalizationStrategy` (cross_platform 4.6.0). */
@Serializable
internal data class AdaptyUILocalizationStrategyRequest(
    @SerialName("resolver") val resolver: String,
    @SerialName("custom_id") val customId: String? = null,
)

internal fun AdaptyUILocalizationStrategy.asAdaptyUILocalizationStrategyRequest(
    customId: String?,
): AdaptyUILocalizationStrategyRequest = AdaptyUILocalizationStrategyRequest(
    resolver = when (resolver) {
        AdaptyUILocalizationResolver.AUTO -> "auto"
        AdaptyUILocalizationResolver.SYSTEM -> "system"
        AdaptyUILocalizationResolver.LEGACY -> "legacy"
    },
    customId = customId.takeIf { customResolver != null },
)
