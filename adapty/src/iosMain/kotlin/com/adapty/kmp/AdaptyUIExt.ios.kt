@file:OptIn(AdaptyKMPInternal::class, ExperimentalForeignApi::class)
@file:Suppress("DEPRECATION") // deprecated native paywall/onboarding ext bridge deprecated APIs

package com.adapty.kmp

import com.adapty.kmp.internal.AdaptyKMPInternal
import com.adapty.kmp.internal.AdaptyUILocalizationResolvers
import com.adapty.kmp.internal.plugin.AdaptyPluginEventHandler
import com.adapty.kmp.internal.plugin.request.createFlowViewRequestJsonString
import com.adapty.kmp.internal.plugin.request.createOnboardingViewRequestJsonString
import com.adapty.kmp.internal.utils.toJsonElementOrThrow
import com.adapty.kmp.models.AdaptyCustomAsset
import com.adapty.kmp.models.AdaptyFlow
import com.adapty.kmp.models.AdaptyOnboarding
import com.adapty.kmp.models.AdaptyProductIdentifier
import com.adapty.kmp.models.AdaptyPurchaseParameters
import com.adapty.kmp.models.AdaptyUILocalizationStrategy
import com.adapty.kmp.models.AdaptyWebPresentation
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.datetime.LocalDateTime
import platform.UIKit.UIViewController

/**
 * Creates a native iOS [UIViewController] containing a flow view (cross_platform 4.0.0) that can
 * be embedded directly in a UIKit or SwiftUI view hierarchy, without depending on the `adapty-ui`
 * module.
 *
 * Call [AdaptyNativeFlowView.dispose] when the view is removed from the hierarchy.
 *
 * @param flow The [AdaptyFlow] to display.
 * @param observer An [AdaptyUIFlowsEventsObserver] to receive flow lifecycle and interaction events.
 * @param preferredLocales The user's locales in order of preference. Pass an empty list to show
 * the flow's default localization.
 * @param localizationStrategy How [preferredLocales] are matched to the flow's localizations.
 * @param startPayload JSON-compatible values the flow script reads at start from
 * `SDKEnv.startPayload`. Throws [IllegalArgumentException] if a value can't be encoded to JSON.
 *
 * @return [AdaptyNativeFlowView] wrapping the native [UIViewController].
 */
public fun AdaptyUI.createNativeFlowView(
    flow: AdaptyFlow,
    observer: AdaptyUIFlowsEventsObserver,
    preferredLocales: List<String>,
    localizationStrategy: AdaptyUILocalizationStrategy = AdaptyUILocalizationStrategy.AUTO,
    customLayoutId: String? = null,
    customTags: Map<String, String>? = null,
    customTimers: Map<String, LocalDateTime>? = null,
    customAssets: Map<String, AdaptyCustomAsset>? = null,
    productPurchaseParams: Map<AdaptyProductIdentifier, AdaptyPurchaseParameters>? = null,
    startPayload: Map<String, Any?>? = null,
): AdaptyNativeFlowView {
    startPayload?.toJsonElementOrThrow()
    val viewId = flow.createNativePlatformViewId()
    val resolverId = localizationStrategy.customResolver?.let { AdaptyUILocalizationResolvers.register(it) }
    val jsonString = createFlowViewRequestJsonString(
        flow = flow,
        preferredLocales = preferredLocales,
        localizationStrategy = localizationStrategy,
        resolverId = resolverId,
        customLayoutId = customLayoutId,
        customTags = customTags,
        customTimers = customTimers,
        customAssets = customAssets,
        productPurchaseParams = productPurchaseParams,
        startPayload = startPayload,
    )

    registerFlowEventsListener(observer = observer, viewId = viewId)

    val viewController = AdaptySwiftBridge.createNativePaywallViewWithJsonString(
        jsonString = jsonString,
        id = viewId,
        onEvent = { eventName, eventDataJsonString ->
            AdaptyPluginEventHandler.onNewEvent(
                eventName = eventName,
                eventDataJsonString = eventDataJsonString ?: ""
            )
        }
    ) as UIViewController

    return AdaptyNativeFlowView(
        viewController = viewController,
        viewId = viewId,
        resolverId = resolverId,
    )
}

/** Pre-4.8.0 signature, kept so binaries compiled against it keep linking. */
@Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
public fun AdaptyUI.createNativeFlowView(
    flow: AdaptyFlow,
    observer: AdaptyUIFlowsEventsObserver,
    preferredLocales: List<String>,
    localizationStrategy: AdaptyUILocalizationStrategy = AdaptyUILocalizationStrategy.AUTO,
    customLayoutId: String? = null,
    customTags: Map<String, String>? = null,
    customTimers: Map<String, LocalDateTime>? = null,
    customAssets: Map<String, AdaptyCustomAsset>? = null,
    productPurchaseParams: Map<AdaptyProductIdentifier, AdaptyPurchaseParameters>? = null,
): AdaptyNativeFlowView = createNativeFlowView(
    flow = flow,
    observer = observer,
    preferredLocales = preferredLocales,
    localizationStrategy = localizationStrategy,
    customLayoutId = customLayoutId,
    customTags = customTags,
    customTimers = customTimers,
    customAssets = customAssets,
    productPurchaseParams = productPurchaseParams,
    startPayload = null,
)

/** Pre-4.6.0 signature, kept so binaries compiled against it keep linking. */
@Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
public fun AdaptyUI.createNativeFlowView(
    flow: AdaptyFlow,
    observer: AdaptyUIFlowsEventsObserver,
    locale: String? = null,
    customLayoutId: String? = null,
    customTags: Map<String, String>? = null,
    customTimers: Map<String, LocalDateTime>? = null,
    customAssets: Map<String, AdaptyCustomAsset>? = null,
    productPurchaseParams: Map<AdaptyProductIdentifier, AdaptyPurchaseParameters>? = null,
): AdaptyNativeFlowView = createNativeFlowView(
    flow = flow,
    observer = observer,
    preferredLocales = listOfNotNull(locale),
    customLayoutId = customLayoutId,
    customTags = customTags,
    customTimers = customTimers,
    customAssets = customAssets,
    productPurchaseParams = productPurchaseParams,
)

/**
 * Creates a native iOS [UIViewController] containing an onboarding view that can be
 * embedded directly in a UIKit or SwiftUI view hierarchy.
 *
 * This allows using Adapty onboardings without depending on the `adapty-ui`
 * Compose Multiplatform module.
 *
 * - You must call [AdaptyNativeOnboardingView.dispose] when the view is removed from the
 *   hierarchy to prevent memory leaks.
 *
 * Example:
 * ```
 * val nativeView = AdaptyUI.createNativeOnboardingView(
 *     onboarding = onboarding,
 *     observer = myOnboardingObserver
 * )
 * // Use nativeView.viewController in UIKit: addChild(nativeView.viewController)
 * // When done:
 * nativeView.dispose()
 * ```
 *
 * @param onboarding The [AdaptyOnboarding] to display.
 * @param observer An [AdaptyUIOnboardingsEventsObserver] to receive onboarding lifecycle and interaction events.
 * @param externalUrlsPresentation Specifies how external URLs should be presented.
 *   Defaults to [AdaptyWebPresentation.IN_APP_BROWSER].
 *
 * @return [AdaptyNativeOnboardingView] wrapping the native [UIViewController].
 *
 * @see AdaptyNativeOnboardingView
 * @see AdaptyUIOnboardingsEventsObserver
 */
@Deprecated(
    "Onboarding is deprecated as of 4.0.0 and will be removed in a future release. Migrate to the Adapty Flow Builder.",
    level = DeprecationLevel.WARNING
)
public fun AdaptyUI.createNativeOnboardingView(
    onboarding: AdaptyOnboarding,
    observer: AdaptyUIOnboardingsEventsObserver,
    externalUrlsPresentation: AdaptyWebPresentation = AdaptyWebPresentation.IN_APP_BROWSER,
): AdaptyNativeOnboardingView {
    val viewId = onboarding.createNativePlatformViewId()
    val jsonString = createOnboardingViewRequestJsonString(
        onboarding = onboarding,
        externalUrlsPresentation = externalUrlsPresentation
    )

    registerOnboardingEventsListener(observer = observer, viewId = viewId)

    val viewController = AdaptySwiftBridge.createNativeOnboardingViewWithJsonString(
        jsonString = jsonString,
        id = viewId,
        onEvent = { eventName, eventDataJsonString ->
            AdaptyPluginEventHandler.onNewEvent(
                eventName = eventName,
                eventDataJsonString = eventDataJsonString ?: ""
            )
        }
    ) as UIViewController

    return AdaptyNativeOnboardingView(
        viewController = viewController,
        viewId = viewId
    )
}
