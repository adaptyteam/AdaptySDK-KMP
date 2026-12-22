package com.adapty.exampleapp

import com.adapty.kmp.models.AdaptyInstallationStatus
import com.adapty.kmp.models.AdaptyExternalAttributionProvider
import com.adapty.kmp.models.AdaptyFlow
import com.adapty.kmp.models.AdaptyInstallationStatusNotDetermined
import com.adapty.kmp.models.AdaptyRefundPreference
import com.adapty.kmp.models.AdaptyRefundSaverSettings
import com.adapty.kmp.models.AdaptyLogLevel
import com.adapty.kmp.models.AdaptyOnboarding
import com.adapty.kmp.models.AdaptyPaywallFetchPolicy
import com.adapty.kmp.models.AdaptyPaywallProduct
import com.adapty.kmp.models.AdaptyProfile
import com.adapty.kmp.models.AdaptyProfileParameters
import com.adapty.kmp.models.AdaptyUIIOSPresentationStyle
import com.adapty.kmp.models.AdaptyWebPresentation
import com.adapty.kmp.models.AdaptyUIFlowView
import com.adapty.kmp.models.AdaptyUIOnboardingView
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

data class AppUiState(
    val adaptyProfile: AdaptyProfile? = null,
    val refundSaverSettings: AdaptyRefundSaverSettings? = null,
    val installationStatus: AdaptyInstallationStatus = AdaptyInstallationStatusNotDetermined,
    val examplePaywall: AdaptyFlow? = null,
    val examplePaywallProducts: List<AdaptyPaywallProduct> = emptyList(),
    val customPaywall: AdaptyFlow? = null,
    val customPaywallProducts: List<AdaptyPaywallProduct> = emptyList(),
    val customPaywallId: String = "",
    val customPaywallLocale: String = "",
    val selectedPolicy: DemoPaywallFetchPolicy = DemoPaywallFetchPolicy.ReloadRevalidatingCacheData,
    val userEnteredCustomerUserId: String = "",
    val savedPaywallIds: Set<String> = setOf(),
    val savedPaywalls: Map<String, AdaptyFlow> = mapOf(),
    val savedOnboardingIds: Set<String> = setOf(),
    val savedOnboardings: Map<String, AdaptyOnboarding> = mapOf(),
    val onboardingLocale: String? = null,
    val showOnboardingToastEvents: Boolean = true,
    val isLoading: Boolean = false,
    val isLoadingOnboard: Boolean = false,
    val nativeOnboardingView: AdaptyOnboarding? = null,
    val nativePaywallView: AdaptyFlow? = null,
    val keptAliveFlowView: AdaptyUIFlowView? = null,
    val lastFlowView: AdaptyUIFlowView? = null,
    val lastRandomCustomerUserId: String? = null,
    val flowActionMode: FlowActionMode = FlowActionMode.App,
    val flowTagsPreset: FlowTagsPreset = FlowTagsPreset.Default,
    val flowTimersPreset: FlowTimersPreset = FlowTimersPreset.Default,
    val flowAssetsPreset: FlowAssetsPreset = FlowAssetsPreset.Default,
    val flowLoadTimeout: Duration? = null,
    val onboardingActionMode: FlowActionMode = FlowActionMode.App,
    val onboardingLinksPresentation: AdaptyWebPresentation = AdaptyWebPresentation.IN_APP_BROWSER,
    val onboardingDefaultAudience: Boolean = false,
    val lastOnboardingView: AdaptyUIOnboardingView? = null,
    val activationOptions: ActivationOptions = ActivationOptions(logLevel = AdaptyLogLevel.VERBOSE),
    val error: Throwable? = null
) {
    enum class DemoPaywallFetchPolicy {
        ReloadRevalidatingCacheData,
        ReturnCacheDataElseLoad,
        ReturnCacheDataIfNotExpiredElseLoadMaxAge10Sec,
        ReturnCacheDataIfNotExpiredElseLoadMaxAge30Sec,
        ReturnCacheDataIfNotExpiredElseLoadMaxAge120Sec;

        fun title(): String = when (this) {
            ReloadRevalidatingCacheData -> "Reload Revalidating Cache Data"
            ReturnCacheDataElseLoad -> "Return Cache Data Else Load"
            ReturnCacheDataIfNotExpiredElseLoadMaxAge10Sec -> "Cache Else Load (Max Age 10sec)"
            ReturnCacheDataIfNotExpiredElseLoadMaxAge30Sec -> "Cache Else Load (Max Age 30sec)"
            ReturnCacheDataIfNotExpiredElseLoadMaxAge120Sec -> "Cache Else Load (Max Age 120sec)"
        }

        fun toAdaptyPaywallFetchPolicy(): AdaptyPaywallFetchPolicy = when (this) {
            ReloadRevalidatingCacheData -> AdaptyPaywallFetchPolicy.ReloadRevalidatingCacheData
            ReturnCacheDataElseLoad -> AdaptyPaywallFetchPolicy.ReturnCacheDataElseLoad
            ReturnCacheDataIfNotExpiredElseLoadMaxAge10Sec ->
                AdaptyPaywallFetchPolicy.ReturnCacheDataIfNotExpiredElseLoad(10.seconds.inWholeMilliseconds)

            ReturnCacheDataIfNotExpiredElseLoadMaxAge30Sec ->
                AdaptyPaywallFetchPolicy.ReturnCacheDataIfNotExpiredElseLoad(30.seconds.inWholeMilliseconds)

            ReturnCacheDataIfNotExpiredElseLoadMaxAge120Sec ->
                AdaptyPaywallFetchPolicy.ReturnCacheDataIfNotExpiredElseLoad(120.seconds.inWholeMilliseconds)
        }
    }

}

enum class FlowActionMode(val title: String) {
    App("App"),
    SdkDefault("SDK default"),
    LogOnly("Log only")
}

enum class FlowTagsPreset(val title: String, val tags: Map<String, String>) {
    Default("Default", emptyMap()),
    Sergey7("Sergey / 7", mapOf("user.name" to "Sergey", "user.streak" to "7")),
    EmptyName5("\"\" / 5", mapOf("user.name" to "", "user.streak" to "5")),
    AnnaOnly("Anna only", mapOf("user.name" to "Anna")),
    WrongCase("User.Name / User.Streak", mapOf("User.Name" to "Sergey", "User.Streak" to "7"))
}

enum class FlowTimersPreset(val title: String) {
    Default("Default"),
    Plus5Min("All +5 min"),
    Plus10Sec("All +10 s"),
    None("No resolver")
}

enum class FlowAssetsPreset(val title: String) {
    Default("Videos"),
    Images("Images + @dark"),
    ImagesNoBullet("Images, no bullet")
}

sealed interface AppUiEvent {
    data object OnClickLogout : AppUiEvent
    data object OnClickIdentifyCustomerUserId : AppUiEvent
    data object OnClickIdentifyRandomCustomerUserId : AppUiEvent
    data object OnClickIdentifyLastCustomerUserId : AppUiEvent
    data object OnClickReloadProfile : AppUiEvent
    data object OnClickUpdateProfile : AppUiEvent
    data object OnClickSetIntegrationIdentifier : AppUiEvent
    data object OnClickUpdateExternalAttribution : AppUiEvent
    data class OnClickUpdateProfileWith(val params: AdaptyProfileParameters) : AppUiEvent
    data class OnClickUpdateAttributionWith(
        val attribution: Map<String, Any>,
        val providers: List<AdaptyExternalAttributionProvider>
    ) : AppUiEvent

    data class OnClickSetLogLevel(val logLevel: AdaptyLogLevel) : AppUiEvent
    data object OnClickSetMissingFallback : AppUiEvent
    data class OnE2EActivationOptionsChanged(val options: ActivationOptions) : AppUiEvent
    data object OnClickE2EActivate : AppUiEvent
    data class OnCustomerUserIdInputChanged(val value: String) : AppUiEvent
    data class OnNewFetchPolicySelected(val policy: AppUiState.DemoPaywallFetchPolicy) : AppUiEvent
    data object OnClickRefreshExamplePaywall : AppUiEvent
    data object OnClickLoadCustomPaywall : AppUiEvent
    data object OnClickLoadCustomPaywallForDefaultAudience : AppUiEvent
    data object OnClickPreloadCustomPaywall : AppUiEvent
    data object OnClickRestorePurchases : AppUiEvent
    data object OnClickResetCustomPaywall : AppUiEvent
    data class OnClickReportTransaction(val transactionId: String, val variationId: String) :
        AppUiEvent

    data class OnClickLogShowPaywall(val flow: AdaptyFlow) : AppUiEvent
    data class OnClickOpenWebPaywall(
        val flow: AdaptyFlow,
        val openIn: AdaptyWebPresentation = AdaptyWebPresentation.EXTERNAL_BROWSER
    ) : AppUiEvent

    data class OnClickOpenWebPaywallForProduct(val product: AdaptyPaywallProduct) : AppUiEvent
    data class OnClickProduct(val product: AdaptyPaywallProduct) : AppUiEvent
    data class OnClickBuyAsUpgrade(
        val product: AdaptyPaywallProduct,
        val oldVendorProductId: String?
    ) : AppUiEvent
    data class OnClickCustomPaywallIdInputChanged(val value: String) : AppUiEvent
    data class OnClickCustomPaywallLocaleInputChanged(val value: String) : AppUiEvent
    data class OnClickUpdateRefundPreference(val refundPreference: AdaptyRefundPreference) :
        AppUiEvent

    data class OnClickUpdateConsent(val consent: Boolean) : AppUiEvent
    data object OnClickGetRefundSaverSettings : AppUiEvent
    data class OnNewPaywallIdAdded(val paywallId: String) : AppUiEvent
    data class OnClickPresentPaywallView(val flow: AdaptyFlow) : AppUiEvent

    data class CreateAndPresentPaywallView(
        val flow: AdaptyFlow,
        val loadProducts: Boolean,
        val iosPresentationStyle: AdaptyUIIOSPresentationStyle
    ) :
        AppUiEvent

    data class OnClickPresentKeepAliveFlowView(val flow: AdaptyFlow) : AppUiEvent
    data object OnClickPresentKeptFlowView : AppUiEvent
    data object OnClickDestroyKeptFlowView : AppUiEvent
    data object OnClickPresentLastFlowView : AppUiEvent
    data object OnClickDestroyLastFlowView : AppUiEvent
    data object OnClickCycleFlowActionMode : AppUiEvent
    data object OnClickCycleFlowTags : AppUiEvent
    data object OnClickCycleFlowTimers : AppUiEvent
    data object OnClickCycleFlowAssets : AppUiEvent
    data object OnClickCycleFlowLoadTimeout : AppUiEvent
    data object OnClickCycleFlowLocale : AppUiEvent
    data object OnClickCycleOnboardingActionMode : AppUiEvent
    data object OnClickToggleOnboardingLinks : AppUiEvent
    data object OnClickToggleOnboardingDefaultAudience : AppUiEvent
    data object OnClickPresentLastOnboarding : AppUiEvent

    data class OnNewOnboardingIdAdded(val onboardingId: String) : AppUiEvent
    data class OnClickPresentOnboarding(
        val onboarding: AdaptyOnboarding,
        val presentationStyle: AdaptyUIIOSPresentationStyle,
        val externalUrlsPresentation: AdaptyWebPresentation
    ) : AppUiEvent

    data class OnClickPresentOnboardingNativeView(val onboarding: AdaptyOnboarding) : AppUiEvent
    data class OnClickPresentPaywallNativeView(val flow: AdaptyFlow) : AppUiEvent
    object OnToggleOnboardingShowToastEvents : AppUiEvent
    data class OnChangeOnboardingLocale(val locale: String) : AppUiEvent
    data object OnClickUpdateInstallationDetails : AppUiEvent
    data object OnCloseNativeOnboardingView : AppUiEvent
    data object OnCloseNativePaywallView : AppUiEvent


}