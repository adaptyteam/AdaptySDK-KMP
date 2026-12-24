package com.adapty.kmp.internal.plugin.request

import com.adapty.kmp.internal.AdaptyKMPInternal
import com.adapty.kmp.internal.utils.asAdaptyValidDateTimeFormat
import com.adapty.kmp.internal.utils.jsonInstance
import com.adapty.kmp.internal.utils.toJsonElementOrThrow
import com.adapty.kmp.models.AdaptyCustomAsset
import com.adapty.kmp.models.AdaptyFlow
import com.adapty.kmp.models.AdaptyProductIdentifier
import com.adapty.kmp.models.AdaptyPurchaseParameters
import com.adapty.kmp.models.AdaptyUILocalizationStrategy
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
internal data class AdaptyUICreateFlowViewRequest(
    @SerialName("flow") val flow: AdaptyFlowRequestResponse,
    @SerialName("preferred_locales") val preferredLocales: List<String>,
    @SerialName("localization_strategy") val localizationStrategy: AdaptyUILocalizationStrategyRequest,
    @SerialName("custom_layout_id") val customLayoutId: String? = null,
    @SerialName("load_timeout") val loadTimeOutInSeconds: Double?,
    @SerialName("preload_products") val preloadProducts: Boolean = false,
    @SerialName("custom_tags") val customTags: Map<String, String>? = null,
    @SerialName("custom_timers") val customTimers: Map<String, String>? = null,
    @SerialName("custom_assets") val customAssets: List<AdaptyCustomAssetRequest>? = null,
    @SerialName("start_payload") val startPayload: JsonObject? = null,
    @SerialName("product_purchase_parameters") val productPurchaseParameters: Map<String, AdaptyPurchaseParametersRequest>? = null,
    @SerialName("enable_safe_area_paddings") val enableSafeAreaPaddings: Boolean = true
)

@AdaptyKMPInternal
public fun createFlowViewRequestJsonString(
    flow: AdaptyFlow,
    preferredLocales: List<String>,
    localizationStrategy: AdaptyUILocalizationStrategy,
    resolverId: String?,
    customLayoutId: String? = null,
    customTags: Map<String, String>?,
    customTimers: Map<String, LocalDateTime>?,
    customAssets: Map<String, AdaptyCustomAsset>?,
    productPurchaseParams: Map<AdaptyProductIdentifier, AdaptyPurchaseParameters>?,
    enableSafeAreaPaddings: Boolean = true,
    startPayload: Map<String, Any?>? = null,
): String = createFlowViewRequestJsonString(
    flow = flow.asAdaptyFlowRequest(),
    preferredLocales = preferredLocales,
    localizationStrategy = localizationStrategy.asAdaptyUILocalizationStrategyRequest(resolverId),
    customLayoutId = customLayoutId,
    customTags = customTags,
    customTimers = customTimers,
    customAssets = customAssets,
    productPurchaseParams = productPurchaseParams,
    enableSafeAreaPaddings = enableSafeAreaPaddings,
    startPayload = startPayload?.toJsonElementOrThrow() as JsonObject?,
)

private fun createFlowViewRequestJsonString(
    flow: AdaptyFlowRequestResponse,
    preferredLocales: List<String>,
    localizationStrategy: AdaptyUILocalizationStrategyRequest,
    customLayoutId: String? = null,
    customTags: Map<String, String>?,
    customTimers: Map<String, LocalDateTime>?,
    customAssets: Map<String, AdaptyCustomAsset>?,
    productPurchaseParams: Map<AdaptyProductIdentifier, AdaptyPurchaseParameters>?,
    enableSafeAreaPaddings: Boolean = true,
    startPayload: JsonObject?,
): String {

    val request = AdaptyUICreateFlowViewRequest(
        flow = flow,
        preferredLocales = preferredLocales,
        localizationStrategy = localizationStrategy,
        customLayoutId = customLayoutId,
        loadTimeOutInSeconds = null,
        customTags = customTags,
        customTimers = customTimers?.asAdaptyValidDateTimeFormat(),
        productPurchaseParameters = productPurchaseParams?.map { (key, value) ->
            key.adaptyProductId to value.asAdaptyPurchaseParametersRequest()
        }?.toMap(),
        customAssets = customAssets?.map { (key, value) ->
            value.asAdaptyCustomAssetRequest(key)
        },
        enableSafeAreaPaddings = enableSafeAreaPaddings,
        startPayload = startPayload,
    )

    return jsonInstance.encodeToString(request)
}
