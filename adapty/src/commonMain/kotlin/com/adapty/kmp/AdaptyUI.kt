@file:Suppress("DEPRECATION") // references the deprecated onboarding API

package com.adapty.kmp

import com.adapty.kmp.internal.AdaptyUIImpl
import com.adapty.kmp.models.AdaptyCustomAsset
import com.adapty.kmp.models.AdaptyErrorCode
import com.adapty.kmp.models.AdaptyFlow
import com.adapty.kmp.models.AdaptyUILocalizationStrategy
import com.adapty.kmp.models.AdaptyOnboarding
import com.adapty.kmp.models.AdaptyProductIdentifier
import com.adapty.kmp.models.AdaptyPurchaseParameters
import com.adapty.kmp.models.AdaptyResult
import com.adapty.kmp.models.AdaptyUIDialogActionType
import com.adapty.kmp.models.AdaptyUIFlowView
import com.adapty.kmp.models.AdaptyUIIOSPresentationStyle
import com.adapty.kmp.models.AdaptyUIOnboardingView
import com.adapty.kmp.models.AdaptyWebPresentation
import kotlinx.datetime.LocalDateTime
import kotlin.time.Duration

/**
 * Singleton for managing Adapty UI components such as flows and onboardings.
 *
 * This interface is responsible for creating, presenting, and dismissing UI views,
 * as well as observing user interactions and lifecycle events for analytics and customization.
 *
 * Typical usage:
 * - Create and display flow or onboarding views
 * - Register observers for UI events
 * - Handle dialog interactions
 *
 * @see AdaptyUIFlowsEventsObserver
 * @see AdaptyUIOnboardingsEventsObserver
 * @see AdaptyUIFlowView
 * @see AdaptyUIOnboardingView
 */
public object AdaptyUI : AdaptyUIContract by AdaptyUIImpl(adaptyPlugin = adaptyPlugin)

internal interface AdaptyUIContract {


    /**
     * Registers an [AdaptyUIOnboardingsEventsObserver] for a specific onboarding view.
     *
     * Use this when working with **native onboarding views** to listen for lifecycle events,
     * user interactions, and analytics for that particular view instance.
     *
     * Each view should have a unique [viewId] so multiple onboardings can be tracked independently.
     *
     * @param observer The observer that will receive onboarding events for this view.
     * @param viewId A unique identifier for the onboarding view.
     *
     * @see AdaptyUIOnboardingsEventsObserver
     */
    @Deprecated(
        "Onboarding is deprecated as of 4.0.0 and will be removed in a future release. Migrate to the Adapty Flow Builder.",
        level = DeprecationLevel.WARNING
    )
    @Suppress("DEPRECATION")
    fun registerOnboardingEventsListener(
        observer: AdaptyUIOnboardingsEventsObserver,
        viewId: String
    )

    /**
     * Unregisters the onboarding event observer for the specified view.
     *
     * Call this when the onboarding view is dismissed or no longer needed
     * to prevent memory leaks and stop receiving events.
     *
     * @param viewId The unique identifier of the onboarding view.
     */
    @Deprecated(
        "Onboarding is deprecated as of 4.0.0 and will be removed in a future release. Migrate to the Adapty Flow Builder.",
        level = DeprecationLevel.WARNING
    )
    fun unregisterOnboardingEventsListener(viewId: String)

    /**
     * Registers an [AdaptyUIFlowsEventsObserver] for a specific flow view.
     *
     * Use this when working with **native flow views** to listen for lifecycle events,
     * user interactions, and analytics for that particular view instance.
     *
     * Each view should have a unique [viewId] so multiple flows can be tracked independently.
     */
    fun registerFlowEventsListener(
        observer: AdaptyUIFlowsEventsObserver,
        viewId: String
    )

    /** Unregisters the flow event observer for the specified view. */
    fun unregisterFlowEventsListener(viewId: String)

    /**
     * Sets a global observer to receive events from flow views (cross_platform 4.0.0).
     */
    fun setFlowsEventsObserver(observer: AdaptyUIFlowsEventsObserver)

    /**
     * Sets the handler for requests a flow makes of the host app — OS permissions and in-app
     * review. Register one only if your flows use those features; see
     * [AdaptyUISystemRequestsHandler] for what happens when none is set.
     */
    fun setSystemRequestsHandler(handler: AdaptyUISystemRequestsHandler)

    /**
     * Sets the resolver that drives purchases and restores started from flow views in **observer
     * mode**. Register one only if you use observer mode; see
     * [AdaptyUIObserverModeResolver].
     */
    fun setObserverModeResolver(resolver: AdaptyUIObserverModeResolver)

    /**
     * Requests an in-app review (cross_platform 4.0.0).
     *
     */
    fun requestAppReview()

    /**
     * Opens a URL natively (cross_platform 4.0.0), honoring [openIn]
     * (`EXTERNAL_BROWSER` → external browser, `IN_APP_BROWSER` → in-app browser).
     *
     * This backs the default `flowViewDidPerformAction` handling of
     * [com.adapty.kmp.models.AdaptyUIAction.OpenUrlAction].
     */
    fun openWebUrl(url: String, openIn: AdaptyWebPresentation = AdaptyWebPresentation.EXTERNAL_BROWSER)


    /**
     * Sets an observer to receive events from AdaptyUI onboardings.
     *
     * Implement [AdaptyUIOnboardingsEventsObserver] to handle onboarding lifecycle events,
     * user interactions, custom actions, and analytics callbacks.
     *
     * Call this method before presenting an onboarding to ensure events are captured.
     *
     * Example:
     * ```
     * Adapty.setOnboardingsEventsObserver(object : AdaptyUIOnboardingsEventsObserver {
     *     override fun onboardingViewOnPaywallAction(
     *         view: AdaptyUIOnboardingView,
     *         meta: AdaptyUIOnboardingMeta,
     *         actionId: String
     *     ) {
     *         // Open a paywall
     *     }
     * })
     * ```
     *
     * @param observer The [AdaptyUIOnboardingsEventsObserver] instance to receive onboarding events.
     *
     * @see AdaptyUIOnboardingsEventsObserver
     */
    @Deprecated(
        "Onboarding is deprecated as of 4.0.0 and will be removed in a future release. Migrate to the Adapty Flow Builder.",
        level = DeprecationLevel.WARNING
    )
    @Suppress("DEPRECATION")
    fun setOnboardingsEventsObserver(observer: AdaptyUIOnboardingsEventsObserver)


    /**
     * Creates a flow view that can be presented to the user.
     *
     * @param flow The [AdaptyFlow] model used to build the view.
     * @param preferredLocales The user's locales in order of preference, for example the device
     * languages. Pass an empty list to show the flow's default localization.
     * [AdaptyUIFlowView.locale] reports the localization that was chosen.
     * @param localizationStrategy How [preferredLocales] are matched to the flow's localizations.
     * @param customLayoutId The id of a custom layout to render instead of the one resolved
     * automatically for the current device
     * @param startPayload JSON-compatible values the flow script reads at start from
     * `SDKEnv.startPayload`, for example to pick the start screen. A value that can't be encoded
     * to JSON fails the call with [com.adapty.kmp.models.AdaptyErrorCode.WRONG_PARAMETER].
     * @return [AdaptyResult] containing the created [AdaptyUIFlowView] or an error.
     */
    suspend fun createFlowView(
        flow: AdaptyFlow,
        preferredLocales: List<String>,
        localizationStrategy: AdaptyUILocalizationStrategy = AdaptyUILocalizationStrategy.AUTO,
        customLayoutId: String? = null,
        loadTimeout: Duration? = null,
        preloadProducts: Boolean = false,
        customTags: Map<String, String>? = null,
        customTimers: Map<String, LocalDateTime>? = null,
        customAssets: Map<String, AdaptyCustomAsset>? = null,
        productPurchaseParams: Map<AdaptyProductIdentifier, AdaptyPurchaseParameters>? = null,
        startPayload: Map<String, Any?>? = null,
    ): AdaptyResult<AdaptyUIFlowView>

    /** Pre-4.8.0 signature, kept so binaries compiled against it keep linking. */
    @Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
    suspend fun createFlowView(
        flow: AdaptyFlow,
        preferredLocales: List<String>,
        localizationStrategy: AdaptyUILocalizationStrategy = AdaptyUILocalizationStrategy.AUTO,
        customLayoutId: String? = null,
        loadTimeout: Duration? = null,
        preloadProducts: Boolean = false,
        customTags: Map<String, String>? = null,
        customTimers: Map<String, LocalDateTime>? = null,
        customAssets: Map<String, AdaptyCustomAsset>? = null,
        productPurchaseParams: Map<AdaptyProductIdentifier, AdaptyPurchaseParameters>? = null
    ): AdaptyResult<AdaptyUIFlowView> = createFlowView(
        flow = flow,
        preferredLocales = preferredLocales,
        localizationStrategy = localizationStrategy,
        customLayoutId = customLayoutId,
        loadTimeout = loadTimeout,
        preloadProducts = preloadProducts,
        customTags = customTags,
        customTimers = customTimers,
        customAssets = customAssets,
        productPurchaseParams = productPurchaseParams,
        startPayload = null,
    )

    /** Pre-4.6.0 signature, kept so binaries compiled against it keep linking. */
    @Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
    suspend fun createFlowView(
        flow: AdaptyFlow,
        locale: String? = null,
        customLayoutId: String? = null,
        loadTimeout: Duration? = null,
        preloadProducts: Boolean = false,
        customTags: Map<String, String>? = null,
        customTimers: Map<String, LocalDateTime>? = null,
        customAssets: Map<String, AdaptyCustomAsset>? = null,
        productPurchaseParams: Map<AdaptyProductIdentifier, AdaptyPurchaseParameters>? = null
    ): AdaptyResult<AdaptyUIFlowView> = createFlowView(
        flow = flow,
        preferredLocales = listOfNotNull(locale),
        customLayoutId = customLayoutId,
        loadTimeout = loadTimeout,
        preloadProducts = preloadProducts,
        customTags = customTags,
        customTimers = customTimers,
        customAssets = customAssets,
        productPurchaseParams = productPurchaseParams,
    )

    /** Presents the provided flow view (cross_platform 4.0.0). */
    suspend fun presentFlowView(
        view: AdaptyUIFlowView,
        iosPresentationStyle: AdaptyUIIOSPresentationStyle = AdaptyUIIOSPresentationStyle.FULLSCREEN
    ): AdaptyResult<Unit>

    /**
     * Dismisses the provided flow view.
     *
     * By default ([destroy] = `true`) the native view is released along with the dismissal, and
     * [view] cannot be presented again.
     *
     * Pass `destroy = false` to keep the native view alive instead: it can be presented again
     * with [presentFlowView], resuming on the screen the user left and with the state the flow
     * had built up. Event observers are global, so nothing needs to be re-registered. A view kept
     * this way is held in memory until it is released with [destroyFlowView].
     *
     * **Behavior change (4.3.0):** earlier versions always kept the dismissed view alive
     * (equivalent to `destroy = false`) with no way to release it. The default is now `true`.
     *
     * @param view The flow view to dismiss.
     * @param destroy Whether to release the native view after it is dismissed. Defaults to `true`.
     * @return [AdaptyResult] indicating success or failure.
     */
    suspend fun dismissFlowView(view: AdaptyUIFlowView, destroy: Boolean = true): AdaptyResult<Unit>

    /** Pre-4.3.0 signature, kept so binaries compiled against it keep linking. */
    @Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
    suspend fun dismissFlowView(view: AdaptyUIFlowView): AdaptyResult<Unit> =
        dismissFlowView(view = view, destroy = true)

    /**
     * Releases a native flow view that was kept alive by `dismissFlowView(view, destroy = false)`.
     *
     * Not needed after a default dismiss, which already releases the view. After this call the
     * view cannot be presented.
     *
     * @param view The flow view to release.
     * @return [AdaptyResult] indicating success or failure (for example if the view was already
     * released).
     */
    suspend fun destroyFlowView(view: AdaptyUIFlowView): AdaptyResult<Unit>

    /**
     * Sends [payload] to the script of the flow shown in [view]. The script receives it as the
     * `applicationMsg` SDK event. Works for a view from [createFlowView] and for an embedded one
     * (the view passed to [AdaptyUIFlowsEventsObserver] callbacks).
     *
     * Completes once the message is passed to the flow, not once the script has handled it. When
     * the order matters, send messages one at a time and wait for each call to complete before
     * sending the next.
     *
     * Send once [AdaptyUIFlowsEventsObserver.flowViewDidAppear] is called: the script starts only
     * after the view is presented, and on Android a message sent before that is dropped while the
     * call still succeeds.
     *
     * Platform differences: on Android, a message sent to an embedded view that has been removed is
     * lost and the call succeeds; iOS fails with [AdaptyErrorCode.WRONG_PARAMETER]. On iOS below 16
     * the call fails with [AdaptyErrorCode.PLATFORM_NOT_SUPPORTED].
     *
     * @param view The flow view to send the message to.
     * @param payload The message. Values can be `String`, `Boolean`, numbers, `null`, lists and
     * nested maps with `String` keys.
     * @return [AdaptyResult] indicating success or failure. Fails with
     * [AdaptyErrorCode.WRONG_PARAMETER] if [payload] holds a value JSON can't hold (another type, or
     * a `NaN` / infinite number); nothing is sent then.
     */
    suspend fun sendAppMessage(view: AdaptyUIFlowView, payload: Map<String, Any?>): AdaptyResult<Unit>

    /**
     * Creates an onboarding view from the provided [AdaptyOnboarding] model.
     *
     * @param onboarding The onboarding configuration object.
     * @param externalUrlsPresentation Specifies how and where external URLs opened from the onboarding
     * should be presented. Defaults to [AdaptyWebPresentation.IN_APP_BROWSER].
     * @return [AdaptyResult] containing the created [AdaptyUIOnboardingView] or an error.
     *
     * @see AdaptyUIOnboardingView
     */
    @Deprecated(
        "Onboarding is deprecated as of 4.0.0 and will be removed in a future release. Migrate to the Adapty Flow Builder.",
        level = DeprecationLevel.WARNING
    )
    suspend fun createOnboardingView(
        onboarding: AdaptyOnboarding,
        externalUrlsPresentation: AdaptyWebPresentation = AdaptyWebPresentation.IN_APP_BROWSER
    ): AdaptyResult<AdaptyUIOnboardingView>

    /**
     * Presents the provided onboarding view.
     *
     * @param view The onboarding view to present.
     * @return [AdaptyResult] indicating success or error.
     */
    @Deprecated(
        "Onboarding is deprecated as of 4.0.0 and will be removed in a future release. Migrate to the Adapty Flow Builder.",
        level = DeprecationLevel.WARNING
    )
    suspend fun presentOnboardingView(
        view: AdaptyUIOnboardingView,
        iosPresentationStyle: AdaptyUIIOSPresentationStyle = AdaptyUIIOSPresentationStyle.FULLSCREEN
    ): AdaptyResult<Unit>

    /**
     * Dismisses the currently displayed onboarding view.
     *
     * @param view The onboarding view to dismiss.
     * @return [AdaptyResult] indicating success or error.
     */
    @Deprecated(
        "Onboarding is deprecated as of 4.0.0 and will be removed in a future release. Migrate to the Adapty Flow Builder.",
        level = DeprecationLevel.WARNING
    )
    suspend fun dismissOnboardingView(view: AdaptyUIOnboardingView): AdaptyResult<Unit>

    /**
     * Displays a simple dialog within the context of a paywall or onboarding view.
     *
     * This can be used to show confirmations, alerts, or prompts with
     * primary and optional secondary actions.
     *
     * @param viewId The unique identifier of the view that owns the dialog.
     * @param title The dialog title.
     * @param content The dialog message body.
     * @param primaryActionTitle Text for the primary action button.
     * @param secondaryActionTitle Optional text for the secondary action button.
     *
     * @return [AdaptyResult] with the [AdaptyUIDialogActionType] representing the user’s choice.
     *
     * @see AdaptyUIDialogActionType
     */
    suspend fun showDialog(
        viewId: String,
        title: String,
        content: String,
        primaryActionTitle: String,
        secondaryActionTitle: String? = null
    ): AdaptyResult<AdaptyUIDialogActionType>
}