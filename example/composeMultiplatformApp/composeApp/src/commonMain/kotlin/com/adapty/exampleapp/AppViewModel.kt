@file:OptIn(ExperimentalTime::class)

package com.adapty.exampleapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adapty.kmp.Adapty
import com.adapty.kmp.AdaptyUI
import com.adapty.kmp.OnInstallationDetailsListener
import com.adapty.kmp.models.AdaptyAndroidSubscriptionUpdateParameters
import com.adapty.kmp.models.AdaptyAndroidSubscriptionUpdateReplacementMode
import com.adapty.kmp.models.AdaptyExternalAttributionProvider
import com.adapty.kmp.models.AdaptyCustomAsset
import com.adapty.kmp.models.AdaptyError
import com.adapty.kmp.models.AdaptyFlow
import com.adapty.kmp.models.AdaptyInstallationDetails
import com.adapty.kmp.models.AdaptyInstallationStatusDetermined
import com.adapty.kmp.models.AdaptyOnboarding
import com.adapty.kmp.models.AdaptyPaywallProduct
import com.adapty.kmp.models.AdaptyPaywallFetchPolicy
import com.adapty.kmp.models.AdaptyProfile
import com.adapty.kmp.models.AdaptyProfileParameters
import com.adapty.kmp.models.AdaptyPurchaseParameters
import com.adapty.kmp.models.AdaptyPurchaseResult
import com.adapty.kmp.models.AdaptyResult
import com.adapty.kmp.models.AdaptyUIIOSPresentationStyle
import com.adapty.kmp.models.AdaptyWebPresentation
import com.adapty.kmp.models.onError
import com.adapty.kmp.models.onSuccess
import androidx.compose.ui.text.intl.LocaleList
import kmpadapty.example.composeapp.generated.resources.Res
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import com.adapty.kmp.models.AdaptyUIFlowView
import kotlin.time.ExperimentalTime

class AppViewModel : ViewModel() {

    private val _uiState: MutableStateFlow<AppUiState> =
        MutableStateFlow(AppUiState(isLoading = true))
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        _uiState.update { it.copy(error = throwable) }
    }

    init {
        initialize()
    }

    private fun initialize() = viewModelScope.launch {
        delay(1000) //Adapty Initialization takes some time
        checkIfAdaptyIsActivated()
        Adapty.setOnProfileUpdatedListener { profile ->
            AppLogger.d("Profile updated (listener): id=${profile.profileId} cuid=${profile.customerUserId} access=${profile.accessLevels.keys}")
            _uiState.update { it.copy(isLoading = false, adaptyProfile = profile) }
        }
        Adapty.setOnInstallationDetailsListener(object : OnInstallationDetailsListener {
            override fun onInstallationDetailsSuccess(details: AdaptyInstallationDetails) {
                AppLogger.d("Installation details event : $details")
                _uiState.update {
                    it.copy(
                        installationStatus = AdaptyInstallationStatusDetermined(details = details)
                    )
                }
            }

            override fun onInstallationDetailsFailure(error: AdaptyError) {
                AppLogger.e("Installation details error: $error")
            }

        })
        if (Constants.E2E_DEFER_ACTIVATION) {
            _uiState.update { it.copy(isLoading = false) }
        } else {
            reloadProfile()
        }
//        loadExamplePaywallAndProducts()
//        loadSavedPaywalls()
    }

    fun onErrorDialogDismissed() = viewModelScope.launch(exceptionHandler) {
        _uiState.update { it.copy(error = null) }
    }

    fun onUiEvent(event: AppUiEvent) = viewModelScope.launch {
        when (event) {
            is AppUiEvent.OnClickLogout -> onClickLogout()
            is AppUiEvent.OnCustomerUserIdInputChanged -> {
                _uiState.update { it.copy(userEnteredCustomerUserId = event.value) }
            }

            is AppUiEvent.OnNewFetchPolicySelected -> {
                _uiState.update { it.copy(selectedPolicy = event.policy) }
            }

            AppUiEvent.OnClickLoadCustomPaywall -> {
                loadCustomPaywall()
            }

            AppUiEvent.OnClickLoadCustomPaywallForDefaultAudience -> {
                loadCustomPaywallForDefaultAudience()
            }

            AppUiEvent.OnClickPreloadCustomPaywall -> {
                preloadCustomPaywall()
            }

            AppUiEvent.OnClickRestorePurchases -> {
                restorePurchases()
            }

            AppUiEvent.OnClickResetCustomPaywall -> {
                _uiState.update {
                    it.copy(
                        customPaywall = null,
                        customPaywallId = "",
                        customPaywallLocale = "",
                        customPaywallProducts = emptyList()
                    )
                }
            }

            is AppUiEvent.OnClickCustomPaywallIdInputChanged -> {
                _uiState.update { it.copy(customPaywallId = event.value) }
            }

            is AppUiEvent.OnClickCustomPaywallLocaleInputChanged -> {
                _uiState.update { it.copy(customPaywallLocale = event.value) }
            }

            AppUiEvent.OnClickRefreshExamplePaywall -> {
                loadExamplePaywallAndProducts()
            }

            AppUiEvent.OnClickIdentifyCustomerUserId -> {
                val customerUserId = uiState.value.userEnteredCustomerUserId
                if (customerUserId.isNotBlank()) {
                    identify(customerUserId.trim())
                }
            }

            AppUiEvent.OnClickIdentifyRandomCustomerUserId -> {
                val customerUserId = "kmp.e2e.${Clock.System.now().toEpochMilliseconds()}"
                _uiState.update { it.copy(lastRandomCustomerUserId = customerUserId) }
                identify(customerUserId)
            }

            AppUiEvent.OnClickIdentifyLastCustomerUserId -> {
                uiState.value.lastRandomCustomerUserId?.let { identify(it) }
            }

            AppUiEvent.OnClickReloadProfile -> {
                reloadProfile()
            }

            AppUiEvent.OnClickUpdateProfile -> {
                updateProfile()
            }

            is AppUiEvent.OnClickUpdateProfileWith -> {
                updateProfile(event.params)
            }

            AppUiEvent.OnClickSetIntegrationIdentifier -> {
                _uiState.update { it.copy(isLoading = true) }
                Adapty.setIntegrationIdentifier(
                    key = "test_integration_identifier",
                    value = "test_value"
                ).logResult("setIntegrationIdentifier")
                _uiState.update { it.copy(isLoading = false) }
            }

            is AppUiEvent.OnClickUpdateExternalAttribution -> {
                _uiState.update { it.copy(isLoading = true) }
                Adapty.updateExternalAttribution(
                    attribution = mapOf("test_key" to "test_value"),
                    provider = AdaptyExternalAttributionProvider.CUSTOM
                ).logResult("updateExternalAttribution(${AdaptyExternalAttributionProvider.CUSTOM.value})")
                _uiState.update { it.copy(isLoading = false) }
            }

            is AppUiEvent.OnClickUpdateAttributionWith -> {
                event.providers.forEach { provider ->
                    Adapty.updateExternalAttribution(
                        attribution = event.attribution,
                        provider = provider
                    ).logResult("updateExternalAttribution(${provider.value})")
                }
            }

            is AppUiEvent.OnClickSetLogLevel -> {
                Adapty.setLogLevel(event.logLevel)
                AppLogger.d("setLogLevel: ${event.logLevel}")
            }

            AppUiEvent.OnClickSetMissingFallback -> {
                Adapty.setFallback(assetId = "no_such_fallback.json").logResult("setFallback(no_such_fallback.json)")
            }

            is AppUiEvent.OnE2EActivationOptionsChanged -> {
                _uiState.update { it.copy(activationOptions = event.options) }
            }

            AppUiEvent.OnClickE2EActivate -> {
                AppInitializer.activate(uiState.value.activationOptions)
                    .onSuccess { reloadProfile() }
                    .onError { error -> _uiState.update { it.copy(error = error) } }
                checkIfAdaptyIsActivated()
            }

            is AppUiEvent.OnClickLogShowPaywall -> {
                AppLogger.d("Invoking Log Show Flow: ${event.flow}")
                Adapty.logShowFlow(flow = event.flow).onError { error ->
                    AppLogger.d("Log Show Flow Error: $error")
                }
            }

            is AppUiEvent.OnClickOpenWebPaywall -> {
                val flowPaywall = event.flow.paywalls.firstOrNull()
                if (flowPaywall == null) {
                    AppLogger.e("Open Web Paywall: flow has no paywalls")
                } else {
                    Adapty.openWebPaywall(flowPaywall = flowPaywall, openIn = event.openIn)
                        .onSuccess { AppLogger.d("Open Web Paywall (${event.openIn}) success") }
                        .onError { error ->
                            AppLogger.e("Open Web Paywall (${event.openIn}) error: $error")
                        }
                }
            }

            is AppUiEvent.OnClickOpenWebPaywallForProduct -> {
                Adapty.openWebPaywall(product = event.product)
                    .logResult("openWebPaywall(product=${event.product.vendorProductId})")
            }

            is AppUiEvent.OnClickProduct -> purchaseProduct(event.product)
            is AppUiEvent.OnClickBuyAsUpgrade -> {
                val oldVendorProductId = event.oldVendorProductId
                if (oldVendorProductId == null) {
                    AppLogger.e("Buy as upgrade: no other product to replace")
                } else {
                    purchaseProduct(
                        paywallProduct = event.product,
                        parameters = AdaptyPurchaseParameters.Builder()
                            .setSubscriptionUpdateParams(
                                AdaptyAndroidSubscriptionUpdateParameters(
                                    oldSubVendorProductId = oldVendorProductId,
                                    replacementMode = AdaptyAndroidSubscriptionUpdateReplacementMode.CHARGE_PRORATED_PRICE
                                )
                            )
                            .setIsOfferPersonalized(true)
                            .build()
                    )
                }
            }
            is AppUiEvent.OnClickReportTransaction -> reportTransaction(
                variationId = event.variationId,
                transactionId = event.transactionId
            )

            is AppUiEvent.OnClickUpdateConsent -> {
                Adapty.updateCollectingRefundDataConsent(event.consent).onError { error ->
                    _uiState.update { it.copy(error = error) }
                }
            }

            is AppUiEvent.OnClickGetRefundSaverSettings -> {
                Adapty.getServerRefundSaverSettings()
                    .onSuccess { settings -> _uiState.update { it.copy(refundSaverSettings = settings) } }
                    .onError { error -> _uiState.update { it.copy(error = error) } }
            }

            is AppUiEvent.OnClickUpdateRefundPreference -> {
                Adapty.updateRefundPreference(event.refundPreference)
                    .onError { error ->
                        _uiState.update { it.copy(error = error) }
                    }
            }

            is AppUiEvent.OnNewPaywallIdAdded -> {
                _uiState.update { currentState ->
                    currentState.copy(savedPaywallIds = setOf(event.paywallId) + currentState.savedPaywallIds)
                }
                loadSavedPaywalls()
            }

            is AppUiEvent.OnClickPresentPaywallView -> {
                presentPaywallView(flow = event.flow)
            }

            is AppUiEvent.CreateAndPresentPaywallView -> createAndPresentPaywallView(
                flow = event.flow,
                loadProducts = event.loadProducts,
                iosPresentationStyle = event.iosPresentationStyle
            )

            is AppUiEvent.OnClickPresentKeepAliveFlowView -> presentKeepAliveFlowView(flow = event.flow)
            AppUiEvent.OnClickPresentKeptFlowView -> presentKeptFlowView()
            AppUiEvent.OnClickDestroyKeptFlowView -> destroyKeptFlowView()
            AppUiEvent.OnClickPresentLastFlowView -> {
                uiState.value.lastFlowView?.present()?.logResult("Present last view")
            }

            AppUiEvent.OnClickDestroyLastFlowView -> {
                uiState.value.lastFlowView?.destroy()?.logResult("Destroy again")
            }

            AppUiEvent.OnClickCycleFlowActionMode -> {
                _uiState.update {
                    val modes = FlowActionMode.entries
                    it.copy(flowActionMode = modes[(it.flowActionMode.ordinal + 1) % modes.size])
                }
                AppLogger.d("Flow action mode: ${uiState.value.flowActionMode.title}")
            }

            AppUiEvent.OnClickCycleFlowTags -> {
                _uiState.update { it.copy(flowTagsPreset = FlowTagsPreset.entries.after(it.flowTagsPreset)) }
                AppLogger.d("Custom tags: ${uiState.value.flowTagsPreset.tags}")
            }

            AppUiEvent.OnClickCycleFlowTimers -> {
                _uiState.update { it.copy(flowTimersPreset = FlowTimersPreset.entries.after(it.flowTimersPreset)) }
                AppLogger.d("Custom timers: ${uiState.value.flowTimersPreset.title}")
            }

            AppUiEvent.OnClickCycleFlowAssets -> {
                _uiState.update { it.copy(flowAssetsPreset = FlowAssetsPreset.entries.after(it.flowAssetsPreset)) }
                AppLogger.d("Custom assets: ${uiState.value.flowAssetsPreset.title}")
            }

            AppUiEvent.OnClickCycleFlowLoadTimeout -> {
                _uiState.update {
                    it.copy(flowLoadTimeout = listOf(null, 2.seconds, 200.milliseconds).after(it.flowLoadTimeout))
                }
                AppLogger.d("Flow load timeout: ${uiState.value.flowLoadTimeout ?: "default"}")
            }

            AppUiEvent.OnClickCycleFlowLocale -> {
                _uiState.update {
                    it.copy(customPaywallLocale = listOf("", "ar", "fr", "en").after(it.customPaywallLocale))
                }
                AppLogger.d("View locale: ${uiState.value.customPaywallLocale.ifBlank { "none" }}")
            }

            AppUiEvent.OnClickCycleOnboardingActionMode -> {
                _uiState.update {
                    it.copy(
                        onboardingActionMode = listOf(FlowActionMode.App, FlowActionMode.SdkDefault)
                            .after(it.onboardingActionMode)
                    )
                }
                AppLogger.d("Onboarding action mode: ${uiState.value.onboardingActionMode.title}")
            }

            AppUiEvent.OnClickToggleOnboardingLinks -> {
                _uiState.update {
                    it.copy(onboardingLinksPresentation = AdaptyWebPresentation.entries.after(it.onboardingLinksPresentation))
                }
                AppLogger.d("Onboarding links: ${uiState.value.onboardingLinksPresentation}")
            }

            AppUiEvent.OnClickToggleOnboardingDefaultAudience -> {
                _uiState.update { it.copy(onboardingDefaultAudience = !it.onboardingDefaultAudience) }
                AppLogger.d("Onboarding default audience: ${uiState.value.onboardingDefaultAudience}")
            }

            AppUiEvent.OnClickPresentLastOnboarding -> {
                uiState.value.lastOnboardingView?.present()?.logResult("Present last onboarding")
            }

            is AppUiEvent.OnNewOnboardingIdAdded -> {
                _uiState.update { currentState ->
                    currentState.copy(savedOnboardingIds = setOf(event.onboardingId) + currentState.savedOnboardingIds)
                }
                loadSavedOnBoardings()
            }

            is AppUiEvent.OnChangeOnboardingLocale -> {
                _uiState.update { currentState ->
                    currentState.copy(onboardingLocale = event.locale)
                }
            }

            is AppUiEvent.OnClickPresentOnboarding -> createAndPresentOnboarding(
                onboarding = event.onboarding,
                presentationStyle = event.presentationStyle,
                externalUrlsPresentation = event.externalUrlsPresentation
            )

            is AppUiEvent.OnClickPresentOnboardingNativeView -> showOnboardingNativeView(event.onboarding)
            is AppUiEvent.OnClickPresentPaywallNativeView -> showNativePaywallView(event.flow)
            AppUiEvent.OnToggleOnboardingShowToastEvents -> {
                _uiState.update { currentState ->
                    currentState.copy(showOnboardingToastEvents = !currentState.showOnboardingToastEvents)
                }
            }

            AppUiEvent.OnClickUpdateInstallationDetails -> {
                getCurrentInstallationStatus()
            }

            AppUiEvent.OnCloseNativeOnboardingView -> {
                _uiState.update { it.copy(nativeOnboardingView = null) }
            }

            AppUiEvent.OnCloseNativePaywallView -> {
                _uiState.update { it.copy(nativePaywallView = null) }
            }

        }
    }

    private fun <T> AdaptyResult<T>.logResult(call: String): AdaptyResult<T> =
        onSuccess { AppLogger.d("$call success${if (it == Unit) "" else ": $it"}") }
            .onError { error ->
                AppLogger.e("$call error: code=${error.code} msg=${error.message} detail=${error.detail}")
                _uiState.update { it.copy(error = error) }
            }

    private suspend fun identify(customerUserId: String) {
        AppLogger.d("Identifying customer user id: $customerUserId")
        Adapty.identify(customerUserId).logResult("identify($customerUserId)")
    }

    fun flowActionMode(): FlowActionMode = _uiState.value.flowActionMode

    fun onboardingActionMode(): FlowActionMode = _uiState.value.onboardingActionMode

    private fun <T> List<T>.after(item: T): T = this[(indexOf(item) + 1) % size]

    private suspend fun getFlow(
        placementId: String,
        fetchPolicy: AdaptyPaywallFetchPolicy = AdaptyPaywallFetchPolicy.Default
    ): AdaptyResult<AdaptyFlow> {
        val loadTimeout = _uiState.value.flowLoadTimeout ?: return Adapty.getFlow(placementId, fetchPolicy)
        return Adapty.getFlow(placementId, fetchPolicy, loadTimeout)
    }

    private fun loadSavedPaywalls() = viewModelScope.launch {
        _uiState.value.savedPaywallIds.forEach { id ->
            loadPaywallData(id)
        }
    }

    private fun loadSavedOnBoardings() = viewModelScope.launch {
        _uiState.value.savedOnboardingIds.forEach { id ->
            loadOnboardingData(id)
        }
    }

    private fun loadPaywallData(id: String) = viewModelScope.launch {

        getFlow(placementId = id)
            .onSuccess {
                _uiState.update { currentUiState ->
                    val updatedPaywalls = currentUiState.savedPaywalls.toMutableMap()
                    updatedPaywalls[id] = it
                    currentUiState.copy(savedPaywalls = updatedPaywalls)
                }
            }
            .onError { error ->
                AppLogger.e("Error loading paywall: $error")
                _uiState.update { it.copy(error = error) }
            }

    }

    @Suppress("DEPRECATION") // onboarding deprecated; no flow replacement yet
    private fun loadOnboardingData(id: String) = viewModelScope.launch {
        val locale = _uiState.value.onboardingLocale.takeIf { !it.isNullOrBlank() }
        val result = if (_uiState.value.onboardingDefaultAudience) {
            AppLogger.d("Fetching onboarding $id for default audience...")
            Adapty.getOnboardingForDefaultAudience(placementId = id, locale = locale)
        } else {
            Adapty.getOnboarding(placementId = id, locale = locale)
        }
        result.onSuccess {
            _uiState.update { currentUiState ->
                val updatedOnboardings = currentUiState.savedOnboardings.toMutableMap()
                updatedOnboardings[id] = it
                currentUiState.copy(savedOnboardings = updatedOnboardings)
            }
        }.onError { error ->
            AppLogger.e("Error loading onboarding: $error")
            _uiState.update { it.copy(error = error) }
        }

    }

    // The locale typed on the Paywall screen, or else the device's locales.
    private fun preferredLocales(): List<String> =
        _uiState.value.customPaywallLocale.takeIf { it.isNotBlank() }?.let { listOf(it) }
            ?: LocaleList.current.localeList.map { it.toLanguageTag() }

    private fun presentPaywallView(flow: AdaptyFlow) =
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            AdaptyUI.createFlowView(
                flow = flow,
                preferredLocales = preferredLocales()
            )
                .onSuccess { view ->
                    _uiState.update { it.copy(lastFlowView = view) }
                    view.present()
                }
                .onError { error -> _uiState.update { it.copy(error = error) } }
            _uiState.update { it.copy(isLoading = false) }
        }

    // Closing this view dismisses it with destroy = false (see AdaptyUIFlowsEventsObserverImpl),
    // so it can be presented again, resuming where the user left off, until it is destroyed.
    private fun presentKeepAliveFlowView(flow: AdaptyFlow) = viewModelScope.launch {
        // Release the previously kept view first: it was dismissed with destroy = false.
        _uiState.value.keptAliveFlowView?.destroy()
        _uiState.update { it.copy(keptAliveFlowView = null) }
        AdaptyUI.createFlowView(flow = flow, preferredLocales = preferredLocales())
            .onSuccess { view ->
                _uiState.update { it.copy(keptAliveFlowView = view, lastFlowView = view) }
                view.present()
            }
            .onError { error -> _uiState.update { it.copy(error = error) } }
    }

    private fun presentKeptFlowView() = viewModelScope.launch {
        val view = _uiState.value.keptAliveFlowView ?: return@launch
        view.present().onError { error -> _uiState.update { it.copy(error = error) } }
    }

    private fun destroyKeptFlowView() = viewModelScope.launch {
        val view = _uiState.value.keptAliveFlowView ?: return@launch
        view.destroy()
            .onSuccess { _uiState.update { it.copy(keptAliveFlowView = null, lastFlowView = view) } }
            .onError { error -> _uiState.update { it.copy(error = error) } }
    }

    fun isKeptAlive(view: AdaptyUIFlowView): Boolean = _uiState.value.keptAliveFlowView?.id == view.id


    @OptIn(ExperimentalResourceApi::class)
    private fun customAssets(preset: FlowAssetsPreset): Map<String, AdaptyCustomAsset> {
        val demoVideo = AdaptyCustomAsset.localVideoFile(path = Res.getUri("files/videos/demo_video.mp4"))
        val images = mapOf(
            "hero_image" to AdaptyCustomAsset.localImageFile(path = Res.getUri("files/images/landscape.png")),
            "hero_image@dark" to AdaptyCustomAsset.localImageFile(path = Res.getUri("files/images/hero_dark.png")),
            "custom_image_bullet" to AdaptyCustomAsset.localImageFile(path = Res.getUri("files/images/Walter_White.png")),
        )
        return mapOf(
            "custom_video_mp4" to demoVideo,
            "hero_video" to demoVideo,
        ) + when (preset) {
            FlowAssetsPreset.Default -> emptyMap()
            FlowAssetsPreset.Images -> images
            FlowAssetsPreset.ImagesNoBullet -> images - "custom_image_bullet"
        }
    }

    private fun customTimers(preset: FlowTimersPreset): Map<String, LocalDateTime>? {
        val now = Clock.System.now()
        val defaults = mapOf(
            "CUSTOM_TIMER_24H" to 86400.seconds,
            "CUSTOM_TIMER_10H" to 36000.seconds,
            "CUSTOM_TIMER_1H" to 3600.seconds,
            "CUSTOM_TIMER_10M" to 600.seconds,
            "CUSTOM_TIMER_1M" to 60.seconds,
            "CUSTOM_TIMER_10S" to 10.seconds,
            "CUSTOM_TIMER_5S" to 5.seconds,
        )
        val durations = when (preset) {
            FlowTimersPreset.Default -> defaults
            FlowTimersPreset.Plus5Min -> defaults.mapValues { 5.minutes }
            FlowTimersPreset.Plus10Sec -> defaults.mapValues { 10.seconds }
            FlowTimersPreset.None -> return null
        }
        return durations.mapValues { (_, duration) -> now.plus(duration).toLocalDateTime(TimeZone.UTC) }
    }

    private fun createAndPresentPaywallView(
        flow: AdaptyFlow,
        loadProducts: Boolean,
        iosPresentationStyle: AdaptyUIIOSPresentationStyle
    ) =
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val state = _uiState.value
            val customTags = mapOf(
                "CUSTOM_TAG_NAME" to "Walter White",
                "CUSTOM_TAG_PHONE" to "+1 234 567890",
                "CUSTOM_TAG_CITY" to "Albuquerque",
                "CUSTOM_TAG_EMAIL" to "walter@white.com",
            ) + state.flowTagsPreset.tags
            val customTimers = customTimers(state.flowTimersPreset)
            val customAssets = customAssets(state.flowAssetsPreset)
            val preferredLocales = preferredLocales()
            AppLogger.d("createFlowView preferredLocales=$preferredLocales customTags=$customTags customTimers(UTC)=$customTimers customAssets=${customAssets.keys}")

            AdaptyUI.createFlowView(
                flow = flow,
                preferredLocales = preferredLocales,
                preloadProducts = loadProducts,
                customTags = customTags,
                customTimers = customTimers,
                customAssets = customAssets
            ).onSuccess { view ->
                _uiState.update { it.copy(lastFlowView = view) }
                view.present(iosPresentationStyle = iosPresentationStyle)
            }.onError { error ->
                _uiState.update { it.copy(error = error) }
            }
            _uiState.update { it.copy(isLoading = false) }
        }


    private fun checkIfAdaptyIsActivated() = viewModelScope.launch {
        val isActivated = Adapty.isActivated()
        AppLogger.d("Adapty is activated: $isActivated")
    }


    private fun restorePurchases() = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }
        Adapty.restorePurchases()
            .onSuccess { adaptyProfile ->
                AppLogger.d("Restore purchase result: $adaptyProfile")
                _uiState.update { it.copy(isLoading = false, adaptyProfile = adaptyProfile) }
            }.onError { error ->
                AppLogger.e("Restore purchase error: $error")
                _uiState.update { it.copy(error = error, isLoading = false) }
            }

    }

    private fun reportTransaction(variationId: String, transactionId: String) =
        viewModelScope.launch {
            AppLogger.d("Invoking report transaction with variationID: $variationId and transactionID: $transactionId")
            Adapty.reportTransaction(
                transactionId = transactionId,
                variationId = variationId
            )
                .onSuccess {
                    AppLogger.d("Transaction reported: $it")
                }.onError { error ->
                    AppLogger.e("Transaction report error: $error")
                    _uiState.update { it.copy(error = error) }
                }
        }

    private fun purchaseProduct(
        paywallProduct: AdaptyPaywallProduct,
        parameters: AdaptyPurchaseParameters? = null
    ) = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }
        AppLogger.d("Purchasing product: $paywallProduct")
        Adapty.makePurchase(paywallProduct, parameters).onSuccess { purchaseResult ->
            AppLogger.d("Purchase result: $purchaseResult")
            when (purchaseResult) {
                is AdaptyPurchaseResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        adaptyProfile = purchaseResult.profile
                    )
                }

                else -> _uiState.update { it.copy(isLoading = false) }
            }
        }.onError { error ->
            AppLogger.e("Purchase error: $error")
            _uiState.update { it.copy(isLoading = false, error = error) }
        }

    }

    private fun onClickLogout() = viewModelScope.launch(exceptionHandler) {
        _uiState.update { it.copy(isLoading = true) }
        Adapty.logout().logResult("logout")

        _uiState.update {
            it.copy(
                isLoading = false,
                adaptyProfile = null,
                examplePaywall = null,
                examplePaywallProducts = emptyList()
            )
        }
        reloadProfile()
        loadExamplePaywallAndProducts()
    }

    private fun updateProfile(
        profileParameters: AdaptyProfileParameters = AdaptyProfileParameters.Builder()
            .withFirstName("John")
            .withLastName("Doe")
            .withBirthday(AdaptyProfile.Date(1990, 1, 1))
            .withGender(AdaptyProfile.Gender.FEMALE)
            .withEmail("example@adapty.io")
            .withCustomAttribute("custom_attribute_key_string", "custom_attribute_value")
            .withCustomAttribute("test_double_key", 12.0)
            .build()
    ) = viewModelScope.launch(exceptionHandler) {
        AppLogger.d("Updating profile...")
        _uiState.update { it.copy(isLoading = true) }

        Adapty.updateProfile(params = profileParameters)
            .onSuccess {
                AppLogger.d("Profile update success")
                _uiState.update { it.copy(isLoading = false) }
            }
            .onError { error ->
                AppLogger.e("Profile update error: $error")
                _uiState.update { it.copy(error = error, isLoading = false) }
            }
    }

    private fun reloadProfile() = viewModelScope.launch(exceptionHandler) {
        AppLogger.d("Fetching profile...")
        _uiState.update { it.copy(isLoading = true) }
        Adapty.getProfile()
            .onSuccess { adaptyProfile ->
                AppLogger.d("Profile is updated: $adaptyProfile")
                _uiState.update { it.copy(adaptyProfile = adaptyProfile, isLoading = false) }
            }.onError { adaptyError ->
                _uiState.update { it.copy(error = adaptyError, isLoading = false) }
            }
    }

    private fun getCurrentInstallationStatus() = viewModelScope.launch(exceptionHandler) {
        AppLogger.d("Getting current installation status...")
        Adapty.getCurrentInstallationStatus()
            .onSuccess { installationStatus ->
                AppLogger.d("Current Installation status is : $installationStatus")
                _uiState.update { it.copy(installationStatus = installationStatus) }
            }.onError { adaptyError ->
                AppLogger.e("Error getting current installation status: $adaptyError")
            }
    }

    private fun loadExamplePaywallAndProducts() = viewModelScope.launch(exceptionHandler) {
        AppLogger.d("Fetching example flow...")
        _uiState.update { it.copy(isLoading = true) }
        var exampleFlow: AdaptyFlow? = null
        Adapty.getFlow(
            placementId = Constants.EXAMPLE_PAYWALL_ID,
            fetchPolicy = _uiState.value.selectedPolicy.toAdaptyPaywallFetchPolicy()

        ).onSuccess { adaptyFlow ->
            AppLogger.d("Example flow is loaded: $adaptyFlow")
            exampleFlow = adaptyFlow
            _uiState.update { it.copy(examplePaywall = adaptyFlow, isLoading = false) }
        }.onError { adaptyError ->
            _uiState.update { it.copy(error = adaptyError, isLoading = false) }
        }

        exampleFlow?.let {
            AppLogger.d("Fetching example flow products...")
            _uiState.update { currentUiState -> currentUiState.copy(isLoading = true) }
            Adapty.getPaywallProducts(flow = it)
                .onSuccess { products ->
                    AppLogger.d("Example paywall products are loaded: $products")
                    _uiState.update { currentUiState ->
                        currentUiState.copy(
                            examplePaywallProducts = products,
                            isLoading = false
                        )
                    }
                }.onError { adaptyError ->
                    _uiState.update { it.copy(error = adaptyError, isLoading = false) }
                }
        }
    }

    // Warms the placement cache only (no UI config / media). A later "Load" is served from that
    // cache only when a cache-using fetch policy (return cache data else load / if not expired)
    // is selected explicitly.
    private fun preloadCustomPaywall() = viewModelScope.launch(exceptionHandler) {
        val customPaywallId = _uiState.value.customPaywallId
        if (customPaywallId.isEmpty()) return@launch

        AppLogger.d("Preloading custom flow placement...")
        _uiState.update { it.copy(isLoading = true) }
        Adapty.preloadFlows(placementIds = listOf(customPaywallId))
            .onSuccess {
                AppLogger.d("Custom flow placement is preloaded: $customPaywallId")
                _uiState.update { it.copy(isLoading = false) }
            }.onError { adaptyError ->
                _uiState.update { it.copy(error = adaptyError, isLoading = false) }
            }
    }

    private fun loadCustomPaywallForDefaultAudience() = viewModelScope.launch(exceptionHandler) {
        val customPaywallId = _uiState.value.customPaywallId
        if (customPaywallId.isEmpty()) return@launch

        AppLogger.d("Fetching custom flow for default audience...")
        Adapty.getFlowForDefaultAudience(
            placementId = customPaywallId,
            fetchPolicy = _uiState.value.selectedPolicy.toAdaptyPaywallFetchPolicy()
        ).logResult("getFlowForDefaultAudience($customPaywallId)")
    }

    private fun loadCustomPaywall() = viewModelScope.launch(exceptionHandler) {
        val customPaywallId = _uiState.value.customPaywallId
        if (customPaywallId.isEmpty()) return@launch

        AppLogger.d("Fetching custom flow...")
        _uiState.update { it.copy(isLoading = true) }
        var flow: AdaptyFlow? = null
        getFlow(
            placementId = customPaywallId,
            fetchPolicy = _uiState.value.selectedPolicy.toAdaptyPaywallFetchPolicy()

        ).onSuccess { adaptyFlow ->
            AppLogger.d("Custom flow is loaded: $adaptyFlow")
            flow = adaptyFlow
            _uiState.update { it.copy(customPaywall = adaptyFlow, isLoading = false) }
        }.onError { adaptyError ->
            _uiState.update { it.copy(error = adaptyError, isLoading = false) }
        }

        flow?.let {
            AppLogger.d("Fetching custom flow products...")
            _uiState.update { currentUiState -> currentUiState.copy(isLoading = true) }
            Adapty.getPaywallProducts(flow = it)
                .onSuccess { products ->
                    AppLogger.d("Custom paywall products are loaded: $products")
                    _uiState.update { currentUiState ->
                        currentUiState.copy(
                            customPaywallProducts = products,
                            isLoading = false
                        )
                    }
                }.onError { adaptyError ->
                    _uiState.update { currentUiState ->
                        currentUiState.copy(
                            error = adaptyError,
                            isLoading = false
                        )
                    }
                }
        }
    }

    @Suppress("DEPRECATION") // onboarding deprecated; no flow replacement yet
    private fun createAndPresentOnboarding(
        onboarding: AdaptyOnboarding,
        presentationStyle: AdaptyUIIOSPresentationStyle,
        externalUrlsPresentation: AdaptyWebPresentation
    ) = viewModelScope.launch {
        _uiState.update { it.copy(isLoadingOnboard = true) }
        AdaptyUI
            .createOnboardingView(onboarding = onboarding, externalUrlsPresentation = externalUrlsPresentation)
            .onSuccess { view ->
                _uiState.update { it.copy(lastOnboardingView = view) }
                view.present(iosPresentationStyle = presentationStyle)
            }
            .onError { adaptyError ->
                _uiState.update { currentState -> currentState.copy(error = adaptyError) }
            }

        _uiState.update { it.copy(isLoadingOnboard = false) }
    }

    private fun showOnboardingNativeView(onboarding: AdaptyOnboarding) = viewModelScope.launch {
        _uiState.update { it.copy(nativeOnboardingView = onboarding) }
    }

    private fun showNativePaywallView(flow: AdaptyFlow) = viewModelScope.launch {
        _uiState.update { it.copy(nativePaywallView = flow) }
    }


}