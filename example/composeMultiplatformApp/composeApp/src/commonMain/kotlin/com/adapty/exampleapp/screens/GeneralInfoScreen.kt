@file:OptIn(ExperimentalTime::class)

package com.adapty.exampleapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adapty.exampleapp.ActivationOptions
import com.adapty.exampleapp.AppLogger
import com.adapty.exampleapp.AppUiEvent
import com.adapty.exampleapp.AppUiState
import com.adapty.exampleapp.AppViewModel
import com.adapty.exampleapp.Constants
import com.adapty.exampleapp.Platform
import com.adapty.exampleapp.components.ListActionTile
import com.adapty.exampleapp.components.ListProductTile
import com.adapty.exampleapp.components.ListSection
import com.adapty.exampleapp.components.ListTextFieldTile
import com.adapty.exampleapp.components.ListTextTile
import com.adapty.exampleapp.getPlatform
import com.adapty.kmp.Adapty
import com.adapty.kmp.models.AdaptyConfig
import com.adapty.kmp.models.AdaptyExternalAttributionProvider
import com.adapty.kmp.models.AdaptyInstallationStatusDetermined
import com.adapty.kmp.models.AdaptyInstallationStatusNotAvailable
import com.adapty.kmp.models.AdaptyFlow
import com.adapty.kmp.models.AdaptyInstallationStatusNotDetermined
import com.adapty.kmp.models.AdaptyRefundPreference
import com.adapty.kmp.models.AdaptyLogLevel
import com.adapty.kmp.models.AdaptyPaywallProduct
import com.adapty.kmp.models.AdaptyProfile
import com.adapty.kmp.models.AdaptyProfileParameters
import com.adapty.kmp.models.AdaptyWebPresentation
import com.adapty.kmp.models.onError
import com.adapty.kmp.models.onSuccess
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime


@Composable
fun GeneralInfoScreen(
    viewModel: AppViewModel = viewModel(),
    modifier: Modifier = Modifier
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (uiState.adaptyProfile != null || Constants.E2E_DEFER_ACTIVATION) {
            GeneralInfoScreenContent(uiState = uiState, onUiEvent = viewModel::onUiEvent)
        }
        if (uiState.isLoading) {
            CircularProgressIndicator()
        }
    }

}


@Composable
private fun GeneralInfoScreenContent(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
        if (Constants.E2E_DEFER_ACTIVATION) {
            E2EActivationSection(uiState, onUiEvent)
        }
        ProfileIdSection(uiState, onUiEvent)
        InstallationDetailsSection(uiState, onUiEvent)
        IdentifyCustomerIdSection(uiState, onUiEvent)
        ProfileInfoSection(uiState, onUiEvent)
        ExampleABPaywallTestSection(uiState, onUiEvent)
        CustomPaywallSection(uiState, onUiEvent)
        OtherActionsSection(uiState, onUiEvent)
        RefundSaverSection(uiState, onUiEvent)
        LogoutSection { onUiEvent(AppUiEvent.OnClickLogout) }
    }
}

@Composable
private fun E2EActivationSection(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit
) {
    val options = uiState.activationOptions
    val update: (ActivationOptions) -> Unit = {
        onUiEvent(AppUiEvent.OnE2EActivationOptionsChanged(it))
    }
    val clusters = listOf<AdaptyConfig.ServerCluster?>(null) + AdaptyConfig.ServerCluster.entries
    val logLevels = AdaptyLogLevel.entries

    ListSection(headerText = "E2E Activation") {
        ListActionTile(
            title = "observerMode",
            subtitle = options.observerMode.toString(),
            onClick = { update(options.copy(observerMode = !options.observerMode)) }
        )
        ListActionTile(
            title = "activateUI",
            subtitle = options.activateUI.toString(),
            onClick = { update(options.copy(activateUI = !options.activateUI)) }
        )
        ListActionTile(
            title = "adaptyAttributionEnabled",
            subtitle = options.adaptyAttributionEnabled.toString(),
            onClick = { update(options.copy(adaptyAttributionEnabled = !options.adaptyAttributionEnabled)) }
        )
        ListActionTile(
            title = if (getPlatform() == Platform.Ios) "appleIdfaCollectionDisabled" else "googleAdIdCollectionDisabled",
            subtitle = options.adIdCollectionDisabled.toString(),
            onClick = { update(options.copy(adIdCollectionDisabled = !options.adIdCollectionDisabled)) }
        )
        ListActionTile(
            title = "serverCluster",
            subtitle = options.serverCluster?.name ?: "not set",
            onClick = {
                val next = clusters[(clusters.indexOf(options.serverCluster) + 1) % clusters.size]
                update(options.copy(serverCluster = next))
            }
        )
        ListActionTile(
            title = "customerUserId",
            subtitle = options.customerUserId ?: "none",
            onClick = {
                update(options.copy(customerUserId = if (options.customerUserId == null) "kmp.e2e.cuid.1" else null))
            }
        )
        ListActionTile(
            title = "logLevel",
            subtitle = options.logLevel.name,
            onClick = {
                update(options.copy(logLevel = logLevels[(options.logLevel.ordinal + 1) % logLevels.size]))
            }
        )
        ListActionTile(
            title = "Activate SDK",
            onClick = { onUiEvent(AppUiEvent.OnClickE2EActivate) }
        )
    }
}

@Composable
fun ProfileIdSection(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit
) {
    val profileId = uiState.adaptyProfile?.profileId
    val isActive = profileId != null
    val clipboardManager = LocalClipboardManager.current

    ListSection(
        headerText = "Adapty Profile Id",
        footerText = "👆🏻 Tap to copy"
    ) {
        ListActionTile(
            title = profileId ?: "null",
            isActive = isActive,
            onClick = {
                profileId?.let {
                    clipboardManager.setText(AnnotatedString(profileId))
                }
            }
        )
    }
}

@Composable
fun InstallationDetailsSection(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit
) {
    val installationStatus = uiState.installationStatus

    when (installationStatus) {
        is AdaptyInstallationStatusDetermined -> {
            ListSection(headerText = "Installation Details") {
                ListTextTile(title = "Status", subtitle = "determined")
                ListTextTile(title = "ID", subtitle = installationStatus.details.installId)
                ListTextTile(
                    title = "Install Time",
                    subtitle = installationStatus.details.installTime.toString()
                )
                ListTextTile(
                    title = "App Launch Count",
                    subtitle = installationStatus.details.appLaunchCount.toString()
                )
                ListTextTile(
                    title = "Payload",
                    subtitle = installationStatus.details.payload?.jsonString
                )
                ListActionTile(
                    title = "Update",
                    onClick = {
                        onUiEvent(AppUiEvent.OnClickUpdateInstallationDetails)
                    }
                )
            }
        }

        AdaptyInstallationStatusNotAvailable -> {
            ListSection(headerText = "Installation Details") {
                ListTextTile(
                    title = "Status",
                    subtitle = "notAvailable"
                )

                ListActionTile(
                    title = "Update",
                    onClick = {
                        onUiEvent(AppUiEvent.OnClickUpdateInstallationDetails)
                    }
                )
            }
        }

        AdaptyInstallationStatusNotDetermined -> {

            ListSection(headerText = "Installation Details") {
                ListTextTile(
                    title = "Status",
                    subtitle = "notDetermined"
                )

                ListActionTile(
                    title = "Update",
                    onClick = {
                        onUiEvent(AppUiEvent.OnClickUpdateInstallationDetails)
                    }
                )
            }
        }
    }


}


@Composable
fun IdentifyCustomerIdSection(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit
) {
    val customerUserId = uiState.adaptyProfile?.customerUserId
    val enteredCustomerUserId = uiState.userEnteredCustomerUserId

    ListSection(headerText = "Customer User Id") {
        if (!customerUserId.isNullOrEmpty()) {
            ListTextTile(title = "Current", subtitle = customerUserId)
        }

        ListTextFieldTile(
            placeholder = "Enter Customer User Id",
            value = enteredCustomerUserId,
            onChanged = { text ->
                onUiEvent(AppUiEvent.OnCustomerUserIdInputChanged(text))
            },
            onSubmitted = {
                onUiEvent(AppUiEvent.OnClickIdentifyCustomerUserId)

            }
        )

        ListActionTile(
            title = "Identify",
            isActive = enteredCustomerUserId.isNotEmpty(),
            onClick = {
                onUiEvent(AppUiEvent.OnClickIdentifyCustomerUserId)
            }
        )

        ListActionTile(
            title = "Identify random CUID",
            onClick = { onUiEvent(AppUiEvent.OnClickIdentifyRandomCustomerUserId) }
        )

        ListActionTile(
            title = "Identify last CUID again",
            subtitle = uiState.lastRandomCustomerUserId,
            isActive = uiState.lastRandomCustomerUserId != null,
            onClick = { onUiEvent(AppUiEvent.OnClickIdentifyLastCustomerUserId) }
        )
    }
}


@Composable
fun ProfileInfoSection(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit
) {
    val profile = uiState.adaptyProfile
    val premium = profile?.accessLevels?.get("premium")

    ListSection(headerText = "Profile") {
        ListTextTile(
            title = "Premium",
            subtitle = if (premium?.isActive == true) "Active" else "Inactive",
            subtitleColor = if (premium?.isActive == true) Color.Green else Color.Red
        )

        ListTextTile(
            title = "Is Lifetime",
            subtitle = if (premium?.isLifetime == true) "true" else "false"
        )

        premium?.activatedAt?.let {
            ListTextTile(
                title = "Activated At",
                subtitle = premium.activatedAt
            )
        }

        premium?.renewedAt?.let {
            ListTextTile(
                title = "Renewed At",
                subtitle = premium.renewedAt
            )
        }

        premium?.expiresAt?.let {
            ListTextTile(
                title = "Expires At",
                subtitle = premium.expiresAt
            )
        }

        ListTextTile(
            title = "Will Renew",
            subtitle = if (premium?.willRenew == true) "true" else "false"
        )

        ListTextTile(
            title = "Subscriptions: ${profile?.subscriptions?.size ?: 0}"
        )

        ListTextTile(
            title = "NonSubscriptions: ${profile?.nonSubscriptions?.size ?: 0}"
        )

        ListTextTile(
            title = "Custom Attributes",
            subtitle = profile?.customAttributes.toString()
        )

        ListTextTile(
            title = "Virtual Currencies",
            subtitle = profile?.virtualCurrencies.toString()
        )

        ListActionTile(
            title = "Update",
            onClick = {
                onUiEvent(AppUiEvent.OnClickReloadProfile)
            },
        )
    }
}


@Composable
private fun RefundSaverSection(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit,
) {
    ListSection(
        headerText = "Refund Saver",
        footerText = null
    ) {
        ListActionTile(
            title = "Update Consent: FALSE",
            isActive = true,
            onClick = {
                onUiEvent(AppUiEvent.OnClickUpdateConsent(false))
            }
        )

        ListActionTile(
            title = "Update Consent: TRUE",
            isActive = true,
            onClick = {
                onUiEvent(AppUiEvent.OnClickUpdateConsent(true))
            }
        )

        ListActionTile(
            title = "Update Preference: NO_PREFERENCE",
            isActive = true,
            onClick = {
                onUiEvent(AppUiEvent.OnClickUpdateRefundPreference(AdaptyRefundPreference.NO_PREFERENCE))
            }
        )

        ListActionTile(
            title = "Update Preference: DECLINE",
            isActive = true,
            onClick = {
                onUiEvent(AppUiEvent.OnClickUpdateRefundPreference(AdaptyRefundPreference.DECLINE))
            }
        )

        ListActionTile(
            title = "Update Preference: GRANT",
            isActive = true,
            onClick = {
                onUiEvent(AppUiEvent.OnClickUpdateRefundPreference(AdaptyRefundPreference.GRANT))
            }
        )

        ListActionTile(
            title = "Update Preference: GRANT_PRORATED",
            isActive = true,
            onClick = {
                onUiEvent(AppUiEvent.OnClickUpdateRefundPreference(AdaptyRefundPreference.GRANT_PRORATED))
            }
        )

        ListActionTile(
            title = "Get Server Settings",
            isActive = true,
            onClick = {
                onUiEvent(AppUiEvent.OnClickGetRefundSaverSettings)
            }
        )

        ListTextTile(
            title = "Server Settings",
            subtitle = uiState.refundSaverSettings.toString()
        )

    }
}

@Composable
private fun ExampleABPaywallTestSection(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit,
) {
    ListSection(headerText = "Example A/B Test") {
        if (uiState.examplePaywall == null) {
            ListTextTile(
                title = "Paywall Placement ID: ${Constants.EXAMPLE_PAYWALL_ID}",
                subtitle = "Loading...",
                subtitleColor = Color.Blue
            )
        } else {
            ListTextTile(
                title = "Paywall Placement ID: ${Constants.EXAMPLE_PAYWALL_ID}",
                subtitle = "OK",
                subtitleColor = Color.Green
            )

            PaywallFetchPolicySelector(
                selectedPolicy = uiState.selectedPolicy,
                onPolicySelected = {
                    onUiEvent(AppUiEvent.OnNewFetchPolicySelected(it))
                }
            )

            PaywallContentSection(
                flow = uiState.examplePaywall,
                products = uiState.examplePaywallProducts,
                onUiEvent = onUiEvent
            )

            ListActionTile(
                title = "Refresh",
                onClick = {
                    onUiEvent(AppUiEvent.OnClickRefreshExamplePaywall)
                }
            )
        }
    }
}


@Composable
private fun LogoutSection(onLogout: () -> Unit) {
    ListSection(
        headerText = null,
        footerText = null
    ) {
        ListActionTile(
            title = "Logout",
            titleColor = Color.Red,
            onClick = onLogout
        )
    }
}


@Composable
private fun CustomPaywallSection(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit,
) {
    ListSection(
        headerText = "Custom Paywall",
        footerText = "Here you can load any paywall by its id and inspect the contents"
    ) {
        PaywallFetchPolicySelector(
            selectedPolicy = uiState.selectedPolicy,
            onPolicySelected = {
                onUiEvent(AppUiEvent.OnNewFetchPolicySelected(it))
            }
        )

        if (uiState.customPaywall == null) {
            ListTextTile(title = "No Paywall Loaded")

            ListTextFieldTile(
                placeholder = "Enter Paywall Locale",
                value = uiState.customPaywallLocale,
                onChanged = {
                    onUiEvent(AppUiEvent.OnClickCustomPaywallLocaleInputChanged(it))
                }
            )

            ListTextFieldTile(
                placeholder = "Enter Paywall Id",
                value = uiState.customPaywallId,
                onChanged = {
                    onUiEvent(AppUiEvent.OnClickCustomPaywallIdInputChanged(it))
                },
                onSubmitted = {
                    onUiEvent(AppUiEvent.OnClickLoadCustomPaywall)
                }
            )

            ListActionTile(
                title = "Use example_ab_test",
                onClick = {
                    onUiEvent(AppUiEvent.OnClickCustomPaywallIdInputChanged(Constants.EXAMPLE_PAYWALL_ID))
                }
            )

            ListActionTile(
                title = "Load",
                isActive = uiState.customPaywallId.isNotEmpty(),
                onClick = {
                    onUiEvent(AppUiEvent.OnClickLoadCustomPaywall)
                }
            )

            ListActionTile(
                title = "Load (default audience)",
                isActive = uiState.customPaywallId.isNotEmpty(),
                onClick = {
                    onUiEvent(AppUiEvent.OnClickLoadCustomPaywallForDefaultAudience)
                }
            )

            ListActionTile(
                title = "Preload (warm cache)",
                isActive = uiState.customPaywallId.isNotEmpty(),
                onClick = {
                    onUiEvent(AppUiEvent.OnClickPreloadCustomPaywall)
                }
            )
        } else {
            ListTextTile(title = "Paywall Id", subtitle = uiState.customPaywall.placement.id)

            PaywallContentSection(
                flow = uiState.customPaywall,
                products = uiState.customPaywallProducts,
                onUiEvent = onUiEvent
            )

            ListActionTile(
                title = "Reload",
                isActive = uiState.customPaywallId.isNotEmpty(),
                onClick = {
                    onUiEvent(AppUiEvent.OnClickLoadCustomPaywall)
                }
            )

            ListActionTile(
                title = "Reset",
                isActive = uiState.customPaywallId.isNotEmpty(),
                onClick = {
                    onUiEvent(AppUiEvent.OnClickResetCustomPaywall)
                }
            )
        }
    }
}

@Composable
private fun OtherActionsSection(
    uiState: AppUiState,
    onUiEvent: (AppUiEvent) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    ListSection(
        headerText = "Other Actions",
        footerText = null
    ) {
        ListActionTile(
            title = "Restore Purchases",
            isActive = !uiState.isLoading,
            onClick = {
                onUiEvent(AppUiEvent.OnClickRestorePurchases)
            }
        )

        ListActionTile(
            title = "Update Profile",
            onClick = {
                onUiEvent(AppUiEvent.OnClickUpdateProfile)
            }
        )

        ListActionTile(
            title = "Set Integration Identifier",
            onClick = {
                onUiEvent(AppUiEvent.OnClickSetIntegrationIdentifier)
            }
        )

        ListActionTile(
            title = "Update Attribution",
            onClick = {
                onUiEvent(AppUiEvent.OnClickUpdateExternalAttribution)
            }
        )

        ListActionTile(
            title = "Set std attrs (1990-02-28)",
            onClick = {
                val params = AdaptyProfileParameters.Builder()
                    .withFirstName("Kmp")
                    .withLastName("E2e")
                    .withGender(AdaptyProfile.Gender.MALE)
                    .withBirthday(AdaptyProfile.Date(1990, 2, 28))
                    .withEmail("kmp.e2e@adapty.io")
                    .withPhoneNumber("+15555550100")
                    .build()
                onUiEvent(AppUiEvent.OnClickUpdateProfileWith(params))
            }
        )

        ListActionTile(
            title = "Set custom attrs plan/score",
            onClick = {
                val params = AdaptyProfileParameters.Builder()
                    .withCustomAttribute("plan", "pro")
                    .withCustomAttribute("score", 42.5)
                    .build()
                onUiEvent(AppUiEvent.OnClickUpdateProfileWith(params))
            }
        )

        ListActionTile(
            title = "Remove custom attr plan",
            onClick = {
                val params = AdaptyProfileParameters.Builder()
                    .withRemovedCustomAttribute("plan")
                    .build()
                onUiEvent(AppUiEvent.OnClickUpdateProfileWith(params))
            }
        )

        ListActionTile(
            title = "Attribution: adjust (nested)",
            onClick = {
                onUiEvent(
                    AppUiEvent.OnClickUpdateAttributionWith(
                        attribution = mapOf(
                            "network" to "qa",
                            "campaign" to "c1",
                            "nested" to mapOf("n" to 1, "items" to listOf(1, 2, 3))
                        ),
                        providers = listOf(AdaptyExternalAttributionProvider.ADJUST)
                    )
                )
            }
        )

        ListActionTile(
            title = "Attribution: all providers",
            onClick = {
                onUiEvent(
                    AppUiEvent.OnClickUpdateAttributionWith(
                        attribution = mapOf("network" to "qa", "campaign" to "c1"),
                        providers = listOf(
                            AdaptyExternalAttributionProvider.APPLE_ADS,
                            AdaptyExternalAttributionProvider.ADJUST,
                            AdaptyExternalAttributionProvider.APPSFLYER,
                            AdaptyExternalAttributionProvider.BRANCH,
                            AdaptyExternalAttributionProvider.TENJIN,
                            AdaptyExternalAttributionProvider.CUSTOM,
                            AdaptyExternalAttributionProvider("google_odm_token"),
                            AdaptyExternalAttributionProvider("my_network"),
                            AdaptyExternalAttributionProvider("  spaced  "),
                        )
                    )
                )
            }
        )

        ListActionTile(
            title = "Attribution: non-JSON values",
            onClick = {
                onUiEvent(
                    AppUiEvent.OnClickUpdateAttributionWith(
                        attribution = mapOf("instant" to Clock.System.now(), "nan" to Double.NaN),
                        providers = listOf(AdaptyExternalAttributionProvider.CUSTOM)
                    )
                )
            }
        )

        ListActionTile(
            title = "Set Log Level: VERBOSE",
            onClick = { onUiEvent(AppUiEvent.OnClickSetLogLevel(AdaptyLogLevel.VERBOSE)) }
        )

        ListActionTile(
            title = "Set Log Level: ERROR",
            onClick = { onUiEvent(AppUiEvent.OnClickSetLogLevel(AdaptyLogLevel.ERROR)) }
        )

        ListActionTile(
            title = "Set Fallback (missing file)",
            onClick = { onUiEvent(AppUiEvent.OnClickSetMissingFallback) }
        )

        ListActionTile(
            title = "Present Code Redemption Sheet",
            onClick = {

                coroutineScope.launch {
                    AppLogger.d("Invoking present code redemption sheet")

                    Adapty.presentCodeRedemptionSheet().onError { error ->
                        AppLogger.e("PaywallContentSection, presentCodeRedemptionSheet, error: $error")
                    }
                }
            }
        )

        // Store messages: pending types are only queued with
        // AdaptyConfig.Builder.withStoreMessagesHandling(AdaptyStoreMessagesHandling.MANUAL) on iOS 16+.
        ListActionTile(
            title = "Get Pending Store Message Types",
            onClick = {
                coroutineScope.launch {
                    Adapty.getPendingStoreMessageTypes()
                        .onSuccess { types ->
                            // null on Android: Google Play can't report pending messages
                            AppLogger.d("Pending store message types: ${types?.map { it.value } ?: "unknown (Android)"}")
                        }
                        .onError { error ->
                            AppLogger.e("getPendingStoreMessageTypes, error: $error")
                        }
                }
            }
        )

        ListActionTile(
            title = "Show Store Messages",
            onClick = {
                coroutineScope.launch {
                    Adapty.showStoreMessages()
                        .onSuccess { AppLogger.d("Store messages processed") }
                        .onError { error ->
                            AppLogger.e("showStoreMessages, error: $error")
                        }
                }
            }
        )
    }
}

@Composable
private fun PaywallContentSection(
    flow: AdaptyFlow,
    products: List<AdaptyPaywallProduct>?,
    onUiEvent: (AppUiEvent) -> Unit
) {
    Column {
        ListTextTile(title = "Name", subtitle = flow.name)
        ListTextTile(title = "Variation", subtitle = flow.variationId)
        ListTextTile(title = "Revision", subtitle = flow.placement.revision.toString())
        ListTextTile(title = "Locale", subtitle = flow.remoteConfigs.firstOrNull()?.locale.orEmpty())

        if (products == null) {
            flow.paywalls.flatMap { it.productIdentifiers }.distinctBy { it.vendorProductId }
                .forEach {
                    ListTextTile(title = it.vendorProductId)
                }
        } else {
            products.forEach { product ->
                ListProductTile(
                    product = product,
                    onClick = { onUiEvent(AppUiEvent.OnClickProduct(product)) },
                    onOpenWebPaywall = { onUiEvent(AppUiEvent.OnClickOpenWebPaywallForProduct(product)) },
                    onBuyAsUpgrade = {
                        val oldVendorProductId = products
                            .firstOrNull { it.vendorProductId != product.vendorProductId }
                            ?.vendorProductId
                        onUiEvent(AppUiEvent.OnClickBuyAsUpgrade(product, oldVendorProductId))
                    }
                )
            }
        }

        ListActionTile(
            title = "Log Show Paywall",
            onClick = {
                onUiEvent(AppUiEvent.OnClickLogShowPaywall(flow))
            }
        )

        ListActionTile(
            title = "Report Transaction",
            onClick = {
                onUiEvent(
                    AppUiEvent.OnClickReportTransaction(
                        transactionId = Constants.TEST_TRANSACTION_ID,
                        variationId = flow.variationId
                    )
                )
            }
        )

        ListActionTile(
            title = "Present View",
            onClick = {
                onUiEvent(AppUiEvent.OnClickPresentPaywallView(flow = flow))
            }
        )

        ListActionTile(
            title = "Open Web Paywall",
            onClick = {
                onUiEvent(AppUiEvent.OnClickOpenWebPaywall(flow = flow))
            }
        )

        ListActionTile(
            title = "Open Web Paywall (in-app)",
            onClick = {
                onUiEvent(
                    AppUiEvent.OnClickOpenWebPaywall(
                        flow = flow,
                        openIn = AdaptyWebPresentation.IN_APP_BROWSER
                    )
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallFetchPolicySelector(
    selectedPolicy: AppUiState.DemoPaywallFetchPolicy,
    onPolicySelected: (AppUiState.DemoPaywallFetchPolicy) -> Unit
) {

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState
        ) {
            Column {
                AppUiState.DemoPaywallFetchPolicy.entries.forEach { policy ->
                    ListItem(
                        modifier = Modifier.clickable {
                            onPolicySelected(policy)
                            showSheet = false
                        },
                        headlineContent = { Text(policy.title()) }
                    )
                }
                ListItem(
                    modifier = Modifier.clickable { showSheet = false },
                    headlineContent = { Text("Cancel") }
                )
            }
        }
    }

    ListActionTile(
        title = "Fetch Policy",
        subtitle = selectedPolicy.title(),
        onClick = { showSheet = true }
    )
    ListActionTile(
        title = "Next fetch policy",
        onClick = {
            val policies = AppUiState.DemoPaywallFetchPolicy.entries
            onPolicySelected(policies[(selectedPolicy.ordinal + 1) % policies.size])
        }
    )
}

