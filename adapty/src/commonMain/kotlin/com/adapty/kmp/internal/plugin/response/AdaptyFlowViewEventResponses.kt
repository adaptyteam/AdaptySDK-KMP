package com.adapty.kmp.internal.plugin.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** `flow_view_did_ask_permission` event payload (cross_platform 4.0.0). */
@Serializable
internal data class AdaptyFlowViewDidAskPermissionResponse(
    @SerialName("view")
    val view: AdaptyUIFlowViewResponse,

    @SerialName("event_id")
    val eventId: String,

    @SerialName("permission")
    val permission: String,

    @SerialName("custom_args")
    val customArgs: Map<String, String>? = null,
)

/** `flow_view_observer_did_initiate_purchase` event payload (cross_platform 4.0.0). */
@Serializable
internal data class AdaptyFlowViewObserverDidInitiatePurchaseResponse(
    @SerialName("view")
    val view: AdaptyUIFlowViewResponse,

    @SerialName("event_id")
    val eventId: String,

    @SerialName("product")
    val product: AdaptyPaywallProductResponse,
)

/** `flow_view_observer_did_initiate_restore` event payload (cross_platform 4.0.0). */
@Serializable
internal data class AdaptyFlowViewObserverDidInitiateRestoreResponse(
    @SerialName("view")
    val view: AdaptyUIFlowViewResponse,

    @SerialName("event_id")
    val eventId: String,
)

/** `flow_view_did_receive_analytic_event` event payload (cross_platform 4.0.0). */
@Serializable
internal data class AdaptyFlowViewDidReceiveAnalyticEventResponse(
    @SerialName("view")
    val view: AdaptyUIFlowViewResponse,

    @SerialName("name")
    val name: String,

    @SerialName("params")
    val params: JsonObject? = null,
)

/** `flow_view_did_ask_localization` event (cross_platform 4.6.0). Sent before the view exists, so it carries no view. */
@Serializable
internal data class AdaptyFlowViewDidAskLocalizationResponse(
    @SerialName("event_id")
    val eventId: String,

    @SerialName("resolver_id")
    val resolverId: String,

    @SerialName("preferred_locales")
    val preferredLocales: List<String> = emptyList(),

    @SerialName("locales")
    val locales: List<String> = emptyList(),

    @SerialName("default_locale")
    val defaultLocale: String? = null,
)
