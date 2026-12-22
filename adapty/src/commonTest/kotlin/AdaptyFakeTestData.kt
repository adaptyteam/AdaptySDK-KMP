@file:Suppress("DEPRECATION") // references the deprecated onboarding API

import com.adapty.kmp.internal.plugin.request.AdaptyFlowPaywallRequestResponse
import com.adapty.kmp.internal.plugin.request.AdaptyFlowRequestResponse
import com.adapty.kmp.internal.plugin.request.AdaptyPaywallProductReferenceRequestResponse
import com.adapty.kmp.internal.plugin.request.AdaptyPlacementRequestResponse
import com.adapty.kmp.internal.plugin.request.asAdaptyFlow
import com.adapty.kmp.internal.plugin.response.AdaptyRemoteConfigResponse
import com.adapty.kmp.models.AdaptyFlow
import com.adapty.kmp.models.AdaptyOnboarding
import com.adapty.kmp.models.AdaptyPaywallProduct
import com.adapty.kmp.models.AdaptyPaywallProductReference
import com.adapty.kmp.models.AdaptyProductSubscription
import com.adapty.kmp.models.AdaptyPeriodUnit
import com.adapty.kmp.models.AdaptyPlacement
import com.adapty.kmp.models.AdaptyPrice
import com.adapty.kmp.models.AdaptyProfile
import com.adapty.kmp.models.AdaptyPromotedProduct
import com.adapty.kmp.models.AdaptyPurchaseResult
import com.adapty.kmp.models.AdaptyRemoteConfig
import com.adapty.kmp.models.AdaptyRenewalType
import com.adapty.kmp.models.AdaptyStoreMessageType
import com.adapty.kmp.models.AdaptySubscriptionBillingPlan
import com.adapty.kmp.models.AdaptySubscriptionCommitmentInfo
import com.adapty.kmp.models.AdaptySubscriptionOffer
import com.adapty.kmp.models.AdaptySubscriptionOfferIdentifier
import com.adapty.kmp.models.AdaptySubscriptionOfferPaymentMode
import com.adapty.kmp.models.AdaptySubscriptionOfferPhase
import com.adapty.kmp.models.AdaptySubscriptionOfferType
import com.adapty.kmp.models.AdaptySubscriptionPeriod
import com.adapty.kmp.models.AdaptySubscriptionPricingTerms
import com.adapty.kmp.models.AdaptyUIDialogActionType
import com.adapty.kmp.models.AdaptyUIOnboardingView
import com.adapty.kmp.models.AdaptyUIFlowView
import com.adapty.kmp.models.AdaptyRefundPreference
import com.adapty.kmp.models.AdaptyRefundSaverSettings
import com.adapty.kmp.models.AdaptyVirtualCurrencyBalance
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

internal object AdaptyFakeTestData {

    const val API_KEY = "PUBLIC_SDK_KEY"
    const val CUSTOMER_USER_ID = "testUserId"
    const val ASSET_ID = "testAssetId"
    const val CURRENT_TIMESTAMP_MILLIS = 1745859166 * 1000L
    const val TEST_DATE = "2025-01-01T12:00:00"
    const val INTEGRATION_KEY = "testIntegrationKey"
    const val INTEGRATION_VALUE = "testIntegrationValue"
    const val TRANSACTION_ID = "test_transaction_id_#1"
    const val APPLE_JWS_TRANSACTION = "eyJhbGciOiJFUzI1NiJ9.test_payload.test_signature"
    const val VARIATION_ID = "test_variation_id_#2"
    const val VARIATION_NAME = "Variation A"
    const val PLACEMENT_ID = "test_placement_id_#3"
    const val SECOND_PLACEMENT_ID = "test_placement_id_#4"
    const val LOCALE = "en"
    const val SECOND_LOCALE = "pt-BR"
    val PREFERRED_LOCALES = listOf(SECOND_LOCALE, LOCALE)
    val FLOW_LOCALES = listOf(LOCALE, SECOND_LOCALE)
    const val LOCALIZATION_EVENT_ID = "test_localization_event_id_#1"
    const val CUSTOM_RESOLVER_ID_PREFIX = "kmp_"
    const val CUSTOM_RESOLVER_ID = "${CUSTOM_RESOLVER_ID_PREFIX}0"
    const val UNKNOWN_RESOLVER_ID = "test_unknown_resolver_id"

    const val ONBOARDING_SCREEN_NAME = "onboarding_screen_name_#1"
    const val ONBOARDING_NAME = "onboarding_name_#4"
    const val ONBOARDING_SCREEN_ORDER = 3

    const val VIEW_ID = "test_view_id_#1"
    const val ONBOARDING_ID = "test_onboarding_id_#1"
    const val ONBOARDING_BUILDER_CONFIG_URL = "https://example.com/onboarding/config"

    // Event-specific constants
    const val EVENT_VIEW_ID = "test_view_id_event"
    const val ACTION_ID = "test_action_id"
    const val SCREEN_CLIENT_ID = "screen_001"
    const val SCREEN_INDEX = 2
    const val TOTAL_SCREENS = 5
    const val PRODUCT_ID = "com.example.product.monthly"
    const val ADAPTY_PRODUCT_ID = "adapty_product_001"
    const val PURCHASE_INTENT_ID = "purchase_intent_id_#1"


    fun getProfile(): AdaptyProfile {

        // One purchase per store: offer ids must decode whatever the device platform is.
        val accessLevels = mapOf(
            "1" to AdaptyProfile.AccessLevel(
                id = "1",
                isActive = true,
                vendorProductId = "1",
                offerId = "intro-pay-up-front-weekly",
                store = "play_store",
                activatedAt = TEST_DATE,
                startsAt = TEST_DATE,
                renewedAt = TEST_DATE,
                expiresAt = TEST_DATE,
                isLifetime = false,
                cancellationReason = "Test Cancellation reason",
                isRefund = false,
                activeIntroductoryOfferType = "pay_up_front",
                activePromotionalOfferType = "free_trial",
                activePromotionalOfferId = "2",
                willRenew = true,
                isInGracePeriod = false,
                unsubscribedAt = TEST_DATE,
                billingIssueDetectedAt = TEST_DATE
            ),
            "2" to AdaptyProfile.AccessLevel(
                id = "2",
                isActive = true,
                vendorProductId = "2",
                offerId = "com.app.intro.weekly",
                store = "app_store",
                activatedAt = TEST_DATE,
                startsAt = TEST_DATE,
                renewedAt = TEST_DATE,
                expiresAt = TEST_DATE,
                isLifetime = false,
                cancellationReason = null,
                isRefund = false,
                activeIntroductoryOfferType = null,
                activePromotionalOfferType = "pay_as_you_go",
                activePromotionalOfferId = "com.app.promo.weekly",
                willRenew = true,
                isInGracePeriod = false,
                unsubscribedAt = null,
                billingIssueDetectedAt = null
            ),
            "premium" to AdaptyProfile.AccessLevel(
                id = "premium",
                isActive = true,
                vendorProductId = PRODUCT_ID,
                store = "app_store",
                activatedAt = TEST_DATE,
                startsAt = null,
                renewedAt = TEST_DATE,
                expiresAt = TEST_DATE,
                isLifetime = false,
                cancellationReason = null,
                isRefund = false,
                activeIntroductoryOfferType = null,
                activePromotionalOfferType = null,
                activePromotionalOfferId = null,
                billingPlan = AdaptySubscriptionBillingPlan.MONTHLY,
                commitmentInfo = getProfileCommitmentInfo(),
                willRenew = true,
                isInGracePeriod = false,
                unsubscribedAt = null,
                billingIssueDetectedAt = null
            )
        )

        val subscriptions = mapOf(
            "1" to getProfileSubscription(store = "play_store", offerId = "intro-pay-up-front-weekly", promoId = "promo-weekly-50"),
            "2" to getProfileSubscription(store = "app_store", offerId = "com.app.intro.weekly", promoId = "com.app.promo.weekly"),
            PRODUCT_ID to AdaptyProfile.Subscription(
                isActive = true,
                vendorProductId = PRODUCT_ID,
                vendorTransactionId = TRANSACTION_ID,
                vendorOriginalTransactionId = TRANSACTION_ID,
                offerId = null,
                store = "app_store",
                activatedAt = TEST_DATE,
                renewedAt = TEST_DATE,
                expiresAt = TEST_DATE,
                startsAt = null,
                isLifetime = false,
                activeIntroductoryOfferType = null,
                activePromotionalOfferType = null,
                activePromotionalOfferId = null,
                billingPlan = AdaptySubscriptionBillingPlan.MONTHLY,
                commitmentInfo = getProfileCommitmentInfo(),
                willRenew = true,
                isInGracePeriod = false,
                unsubscribedAt = null,
                billingIssueDetectedAt = null,
                isSandbox = true,
                isRefund = false,
                cancellationReason = null
            ),
        )

        val customAttributes = mapOf(
            "test_attribute" to "test_value",
            "test_attribute_2" to 12.0
        )

        return AdaptyProfile(
            profileId = "1",
            segmentId = "1",
            customerUserId = "1",
            accessLevels = accessLevels,
            subscriptions = subscriptions,
            nonSubscriptions = mapOf(),
            customAttributes = customAttributes,
            isTestUser = false,
            virtualCurrencies = mapOf(
                "coins" to AdaptyVirtualCurrencyBalance(available = 120),
                "Coins" to AdaptyVirtualCurrencyBalance(available = 0),
            ),
        )
    }

    private fun getProfileSubscription(store: String, offerId: String, promoId: String) =
        AdaptyProfile.Subscription(
            isActive = true,
            vendorProductId = "weekly.premium.599",
            vendorTransactionId = "tx-$store",
            vendorOriginalTransactionId = "original-tx-$store",
            offerId = offerId,
            store = store,
            activatedAt = TEST_DATE,
            renewedAt = TEST_DATE,
            expiresAt = TEST_DATE,
            startsAt = TEST_DATE,
            isLifetime = false,
            activeIntroductoryOfferType = null,
            activePromotionalOfferType = "pay_up_front",
            activePromotionalOfferId = promoId,
            willRenew = true,
            isInGracePeriod = false,
            unsubscribedAt = null,
            billingIssueDetectedAt = null,
            isSandbox = true,
            isRefund = false,
            cancellationReason = null
        )

    fun getProfileCommitmentInfo(): AdaptyProfile.SubscriptionCommitmentInfo =
        AdaptyProfile.SubscriptionCommitmentInfo(
            billingPeriodNumber = 3,
            totalBillingPeriods = 12,
            expiresAt = TEST_DATE
        )

    internal fun getFlowRequestResponse(): AdaptyFlowRequestResponse {
        val placement = AdaptyPlacementRequestResponse(
            developerId = "123",
            audienceName = "testAudience",
            revision = 1,
            abTestName = "test",
            placementAudienceVersionId = "test",
            isTrackingPurchases = false,
        )
        val remoteConfigJson = buildJsonObject {
            put("stringKey", "testString")
            put("intKey", 123)
            put("doubleKey", 123.0)
            put("booleanKey", true)
            put("objectKey", buildJsonObject {
                put("stringKey", "testString")
            })
        }.toString()
        val productRef = AdaptyPaywallProductReferenceRequestResponse(
            vendorProductId = "1",
            adaptyProductId = "1",
            productType = "productType",
            accessLevelId = "accessLevelId",
            pricingTerms = listOf(
                AdaptyPaywallProductReferenceRequestResponse.PricingTerms(
                    billingPlanId = "up_front",
                    promotionalOfferId = "promotionalOfferId - #3",
                    winBackOfferId = "winBackOfferId -#2",
                ),
                AdaptyPaywallProductReferenceRequestResponse.PricingTerms(
                    billingPlanId = "monthly",
                    promotionalOfferId = "promotionalOfferId - #6",
                ),
                AdaptyPaywallProductReferenceRequestResponse.PricingTerms(
                    billingPlanId = "future_billing_plan",
                ),
            ),
            basePlanId = "basePlanId - #4",
            offerId = "offerId - #5",
        )
        return AdaptyFlowRequestResponse(
            placement = placement,
            flowId = "456",
            flowName = "testPaywall",
            variationId = "1",
            variationName = VARIATION_NAME,
            remoteConfigs = listOf(
                AdaptyRemoteConfigResponse(locale = "en", jsonString = remoteConfigJson)
            ),
            flowVersionId = null,
            variations = listOf(
                AdaptyFlowPaywallRequestResponse(
                    placement = placement,
                    paywallId = "456",
                    paywallName = "testPaywall",
                    variationId = "1",
                    products = listOf(productRef),
                    webPurchaseUrl = null,
                )
            ),
            payloadData = "testPayloadData",
            responseCreatedAt = 0L,
        )
    }

    fun getFlow(): AdaptyFlow = getFlowRequestResponse().asAdaptyFlow()


    fun getPaywallProductList(): List<AdaptyPaywallProduct> {
        val price = AdaptyPrice(
            currencyCode = "USD",
            currencySymbol = "$",
            amount = 9.99,
            localizedString = "$9.99"
        )

        val subscriptionPeriod = AdaptySubscriptionPeriod(
            unit = AdaptyPeriodUnit.MONTH,
            numberOfUnits = 1
        )

        val offerPhase = AdaptySubscriptionOfferPhase(
            price = price,
            numberOfPeriods = 1,
            paymentMode = AdaptySubscriptionOfferPaymentMode.FREE_TRIAL,
            subscriptionPeriod = subscriptionPeriod,
            localizedSubscriptionPeriod = "1 month",
            localizedNumberOfPeriods = "1"
        )

        val offer = AdaptySubscriptionOffer(
            offerIdentifier = AdaptySubscriptionOfferIdentifier(
                id = "intro_offer",
                type = AdaptySubscriptionOfferType.INTRODUCTORY
            ),
            phases = listOf(offerPhase),
            offerTags = listOf("welcome")
        )

        val subscription = AdaptyProductSubscription(
            groupIdentifier = "com.example.group",
            period = subscriptionPeriod,
            localizedPeriod = "1 month",
            pricingTerms = getSubscriptionPricingTerms(),
            offer = offer,
            renewalType = AdaptyRenewalType.AUTORENEWABLE,
            basePlanId = "base_plan_001"
        )

        val product = AdaptyPaywallProduct(
            vendorProductId = "com.example.product.monthly",
            adaptyProductId = "adapty_product_001",
            paywallVariationId = "variation_1",
            paywallProductIndex = 1,
            paywallABTestName = "main_test",
            paywallName = "Main Paywall",
            localizedDescription = "Full access to premium features.",
            localizedTitle = "Premium Monthly",
            isFamilyShareable = true,
            regionCode = "US",
            price = price,
            subscription = subscription,
            payloadData = null,
            accessLevelId = "accessLevelId",
            productType = "productType",
            webPurchaseUrl = "https://example.com",
        )

        val androidProduct = product.copy(
            vendorProductId = "com.example.product.android",
            paywallProductIndex = 2,
            regionCode = null,
            subscription = AdaptyProductSubscription(
                period = subscriptionPeriod,
                localizedPeriod = "1 month",
                offer = AdaptySubscriptionOffer(
                    offerIdentifier = AdaptySubscriptionOfferIdentifier(
                        id = "android_offer",
                        type = AdaptySubscriptionOfferType.PROMOTIONAL
                    ),
                    phases = listOf(offerPhase),
                    offerTags = emptyList()
                ),
                renewalType = AdaptyRenewalType.PREPAID,
                basePlanId = "base_plan_002"
            )
        )

        return listOf(product, androidProduct)
    }

    fun getSubscriptionPricingTerms(): AdaptySubscriptionPricingTerms = AdaptySubscriptionPricingTerms(
        billingPlan = AdaptySubscriptionBillingPlan.MONTHLY,
        billingPrice = AdaptyPrice(
            currencyCode = "USD",
            currencySymbol = "$",
            amount = 6.99,
            localizedString = "$6.99"
        ),
        billingPeriod = AdaptySubscriptionPeriod(unit = AdaptyPeriodUnit.MONTH, numberOfUnits = 1),
        commitmentInfo = AdaptySubscriptionCommitmentInfo(
            price = AdaptyPrice(
                currencyCode = "USD",
                currencySymbol = "$",
                amount = 83.88,
                localizedString = "$83.88"
            ),
            period = AdaptySubscriptionPeriod(unit = AdaptyPeriodUnit.YEAR, numberOfUnits = 1)
        )
    )

    fun getPromotedProduct(purchaseIntentId: String? = PURCHASE_INTENT_ID): AdaptyPromotedProduct {
        val paywallProduct = getPaywallProductList().first()
        return AdaptyPromotedProduct(
            vendorProductId = paywallProduct.vendorProductId,
            localizedDescription = paywallProduct.localizedDescription,
            localizedTitle = paywallProduct.localizedTitle,
            isFamilyShareable = paywallProduct.isFamilyShareable,
            regionCode = paywallProduct.regionCode,
            price = paywallProduct.price,
            subscription = paywallProduct.subscription,
            payloadData = null,
            purchaseIntentId = purchaseIntentId,
        )
    }


    fun getSuccessPurchaseResult(): AdaptyPurchaseResult {
        return AdaptyPurchaseResult.Success(profile = getProfile())
    }

    fun getRefundSaverSettings(): AdaptyRefundSaverSettings = AdaptyRefundSaverSettings(
        collectingRefundDataConsent = true,
        appDefaultCollectingRefundDataConsent = false,
        refundPreference = AdaptyRefundPreference.DECLINE,
    )

    const val UNKNOWN_REFUND_PREFERENCE = "grant_if_asked_twice"

    const val GET_SERVER_REFUND_SAVER_SETTINGS_RESPONSE_WITHOUT_CONSENT = """{"success": {
        "collecting_refund_data_default": true,
        "refund_preference": "$UNKNOWN_REFUND_PREFERENCE"
    }}"""

    fun getStoreMessageTypes(): List<AdaptyStoreMessageType> = listOf(
        AdaptyStoreMessageType.GENERIC,
        AdaptyStoreMessageType.PRICE_INCREASE_CONSENT,
        AdaptyStoreMessageType.BILLING_ISSUE,
        AdaptyStoreMessageType.WIN_BACK_OFFER,
        // Reasons without a constant arrive as storekit_<rawValue> and must round-trip verbatim
        AdaptyStoreMessageType("storekit_7"),
        AdaptyStoreMessageType("storekit_-42"),
    )

    fun getOnboarding(): AdaptyOnboarding {
        return AdaptyOnboarding(
            placement = AdaptyPlacement(
                id = "123",
                audienceName = "testAudience",
                abTestName = "test",
                revision = 1,
                placementAudienceVersionId = "test"
            ),
            id = ONBOARDING_ID,
            name = ONBOARDING_NAME,
            variationId = "1",
            remoteConfig = null,
            payloadData = null,
            requestLocale = LOCALE,
            responseCreatedAt = 0L,
            onboardingBuilderConfigUrl = ONBOARDING_BUILDER_CONFIG_URL
        )
    }

    fun getUIFlowView(): AdaptyUIFlowView {
        return AdaptyUIFlowView(
            id = VIEW_ID,
            placementId = PLACEMENT_ID,
            variationId = VARIATION_ID,
            locale = LOCALE
        )
    }

    fun getUIOnboardingView(): AdaptyUIOnboardingView {
        return AdaptyUIOnboardingView(
            id = VIEW_ID,
            placementId = PLACEMENT_ID,
            variationId = VARIATION_ID
        )
    }

    fun getDialogActionType(): AdaptyUIDialogActionType {
        return AdaptyUIDialogActionType.PRIMARY
    }

    // =========================================================================
    // Native bridge samples: payloads the iOS and Android SDKs really send, from the
    // React Native SDK integration suite (src/__tests__/integration/shared/bridge-samples
    // and its flow / onboarding event samples). Decoding them checks the KMP wire models
    // against the native side rather than against payloads built by KMP itself.
    // =========================================================================

    private const val FLOW_PLACEMENT = """{
        "developer_id": "test_placement",
        "ab_test_name": "test_ab",
        "audience_name": "all_users",
        "revision": 1,
        "placement_audience_version_id": "v1"
    }"""

    private const val FLOW_VARIATION = """{
        "placement": $FLOW_PLACEMENT,
        "paywall_id": "paywall_test_placement",
        "paywall_name": "test_placement",
        "variation_id": "variation_123",
        "products": [{
            "vendor_product_id": "com.example.product",
            "adapty_product_id": "adapty_product",
            "access_level_id": "premium",
            "product_type": "subscription"
        }]
    }"""

    const val GET_FLOW_RESPONSE = """{"success": {
        "placement": $FLOW_PLACEMENT,
        "flow_id": "flow_test_placement",
        "flow_name": "test_placement",
        "variation_id": "variation_123",
        "variation_name": "Variation A",
        "variations": [$FLOW_VARIATION],
        "ui_schema": {
            "layouts": [{"flow_layout_id": "layout1"}],
            "grids": [{"platforms": "all", "h_breakpoints": [320], "cells": [0]}],
            "locales": ["$LOCALE", "$SECOND_LOCALE"],
            "default_locale": "$LOCALE"
        },
        "response_created_at": 1704067200000
    }}"""

    const val GET_PAYWALL_PRODUCTS_RESPONSE = """{"success": [{
        "vendor_product_id": "com.example.monthly",
        "adapty_product_id": "monthly_id",
        "access_level_id": "premium",
        "product_type": "subscription",
        "paywall_product_index": 0,
        "paywall_variation_id": "test_variation_123",
        "paywall_ab_test_name": "test_ab",
        "paywall_name": "Test Flow",
        "localized_description": "Monthly Premium Subscription",
        "localized_title": "Premium Monthly",
        "is_family_shareable": false,
        "price": {"amount": 9.99, "currency_code": "USD", "currency_symbol": "$", "localized_string": "$9.99"}
    }]}"""

    const val GET_PAYWALL_PRODUCTS_RESPONSE_ANDROID = """{"success": [{
        "vendor_product_id": "com.example.yearly",
        "adapty_product_id": "yearly_id",
        "access_level_id": "premium",
        "product_type": "subscription",
        "paywall_product_index": 0,
        "paywall_variation_id": "test_variation_123",
        "paywall_ab_test_name": "test_ab",
        "paywall_name": "Test Flow",
        "localized_description": "Yearly Premium Subscription",
        "localized_title": "Premium Yearly",
        "price": {"amount": 59.99, "currency_code": "USD", "localized_string": "$59.99"},
        "subscription": {
            "base_plan_id": "yearly-base",
            "renewal_type": "autorenewable",
            "period": {"unit": "year", "number_of_units": 1}
        }
    }]}"""

    const val GET_PROFILE_RESPONSE_WITH_CUSTOM_ATTRS = """{"success": {
        "profile_id": "profile_123",
        "customer_user_id": "user_123",
        "segment_hash": "segment_abc",
        "is_test_user": false,
        "timestamp": 1704067200000,
        "applied_attribution_sources": ["apple_search_ads"],
        "custom_attributes": {"user_level": 42, "referral_code": "FRIEND2024"}
    }}"""

    private const val PROFILE_WITH_MINIMAL_ACCESS_LEVEL = """{
        "segment_hash": "restored_hash",
        "is_test_user": false,
        "timestamp": -1,
        "custom_attributes": {},
        "paid_access_levels": {
            "premium": {
                "id": "premium",
                "is_active": true,
                "vendor_product_id": "com.example.premium",
                "store": "app_store",
                "activated_at": "2026-01-01T00:00:00Z",
                "is_lifetime": false,
                "will_renew": true,
                "is_in_grace_period": false,
                "is_refund": false
            }
        },
        "subscriptions": {},
        "non_subscriptions": {},
        "profile_id": "restored_profile_123"
    }"""

    const val RESTORE_PURCHASES_RESPONSE_WITH_PREMIUM = """{"success": $PROFILE_WITH_MINIMAL_ACCESS_LEVEL}"""

    const val GET_CURRENT_INSTALLATION_STATUS_RESPONSE_DETERMINED = """{"success": {
        "status": "determined",
        "details": {
            "install_id": "install_abc123",
            "install_time": "2024-01-15T10:30:00Z",
            "app_launch_count": 42,
            "payload": "test_payload_data"
        }
    }}"""

    const val GET_CURRENT_INSTALLATION_STATUS_RESPONSE_NOT_DETERMINED = """{"success": {"status": "not_determined"}}"""

    const val GET_CURRENT_INSTALLATION_STATUS_RESPONSE_NOT_AVAILABLE = """{"success": {"status": "not_available"}}"""

    const val ADAPTY_UI_CREATE_FLOW_VIEW_RESPONSE =
        """{"success": {"id": "mock_flow_view_123", "placement_id": "test_placement", "variation_id": "variation_123"}}"""

    const val ADAPTY_UI_SHOW_DIALOG_RESPONSE_SECONDARY = """{"success": "secondary"}"""

    // =========================================================================
    // Global events
    // =========================================================================

    const val EVENT_INSTALLATION_DETAILS_SUCCESS = """{
        "id": "on_installation_details_success",
        "details": {
            "app_launch_count": 8,
            "payload": "{}",
            "install_time": "2025-12-16T12:08:41.041Z",
            "install_id": "some-install-id"
        }
    }"""

    const val EVENT_INSTALLATION_DETAILS_FAIL = """{
        "id": "on_installation_details_fail",
        "error": {"adapty_code": 2004, "message": "Failed to fetch installation details"}
    }"""

    // =========================================================================
    // Flow view events
    // =========================================================================

    const val FLOW_VIEW_ID = "9EC086AC-BE4F-4FB2-AABE-8AD31AF03BDF"

    private const val FLOW_VIEW = """{
        "variation_id": "3968c273-f247-4b9f-bd90-305be39d6414",
        "placement_id": "3968c273-f247-4b9f-bd90-305be39d6414",
        "id": "$FLOW_VIEW_ID"
    }"""

    private const val IOS_YEARLY_PRODUCT = """{
        "access_level_id": "premium",
        "vendor_product_id": "yearly.premium.6999",
        "localized_title": "1 Year Premium",
        "localized_description": "1 Year Premium Description",
        "paywall_ab_test_name": "rt.Short.Overlay.Video.DarkMode.Toggle2 (Copy)",
        "price": {"currency_code": "USD", "currency_symbol": "$", "localized_string": "$69.99", "amount": 69.99},
        "paywall_product_index": 1,
        "paywall_name": "rt.Short.Overlay.Video.DarkMode.Toggle2 (Copy)",
        "product_type": "annual",
        "paywall_variation_id": "3968c273-f247-4b9f-bd90-305be39d6414",
        "adapty_product_id": "4f930955-b0e4-47c3-8bb9-abd1bbdccabd",
        "region_code": "US",
        "is_family_shareable": false,
        "subscription": {
            "period": {"unit": "year", "number_of_units": 1},
            "offer": {
                "phases": [{
                    "number_of_periods": 1,
                    "payment_mode": "free_trial",
                    "localized_number_of_periods": "1 month",
                    "localized_subscription_period": "1 month",
                    "subscription_period": {"unit": "month", "number_of_units": 1},
                    "price": {"amount": 0, "currency_code": "USD", "localized_string": "$0.00"}
                }],
                "offer_identifier": {"type": "introductory"}
            },
            "group_identifier": "20770576",
            "localized_period": "1 year"
        }
    }"""

    private const val ANDROID_YEARLY_PRODUCT = """{
        "subscription": {
            "base_plan_id": "yearly-premium-6999-base",
            "localized_period": "1 year",
            "offer_tags": [],
            "renewal_type": "autorenewable",
            "period": {"unit": "year", "number_of_units": 1}
        },
        "region_code": "US",
        "access_level_id": "premium",
        "localized_title": "1 Year Premium",
        "vendor_product_id": "yearly.premium.6999",
        "localized_description": "1 Year Premium Description",
        "paywall_ab_test_name": "rt.Short.Overlay.Video.DarkMode.Toggle2 (Copy)",
        "price": {"currency_code": "USD", "currency_symbol": "$", "localized_string": "$69.99", "amount": 69.99},
        "paywall_product_index": 1,
        "paywall_name": "rt.Short.Overlay.Video.DarkMode.Toggle2 (Copy)",
        "product_type": "annual",
        "paywall_variation_id": "3968c273-f247-4b9f-bd90-305be39d6414",
        "adapty_product_id": "4f930955-b0e4-47c3-8bb9-abd1bbdccabd"
    }"""

    const val FLOW_USER_ACTION_SYSTEM_BACK = """{
        "view": {
            "id": "99cc6779-cf80-4fca-ae3c-9d7a7bca0fed",
            "placement_id": "AdaptyRnSdkExample1",
            "variation_id": "a24a2d05-93fe-4bcc-a76e-eef7690a436c"
        },
        "action": {"type": "system_back"},
        "id": "flow_view_did_perform_action"
    }"""

    const val IOS_FLOW_PURCHASE_STARTED = """{"view": $FLOW_VIEW, "product": $IOS_YEARLY_PRODUCT, "id": "flow_view_did_start_purchase"}"""

    const val ANDROID_FLOW_PURCHASE_STARTED = """{"product": $ANDROID_YEARLY_PRODUCT, "view": $FLOW_VIEW, "id": "flow_view_did_start_purchase"}"""

    const val IOS_FLOW_PURCHASE_COMPLETED_SUCCESS = """{
        "view": {
            "id": "88df97f8-ca94-43a4-bd4a-1749a89988e8",
            "placement_id": "AdaptyRnSdkExample1",
            "variation_id": "a24a2d05-93fe-4bcc-a76e-eef7690a436c"
        },
        "product": $IOS_YEARLY_PRODUCT,
        "purchased_result": {
            "type": "success",
            "apple_jws_transaction": "eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiIsImtpZCI6IjEyMzQ1Njc4OTAifQ.eyJpc3MiOiJodHRwczovL2FwcGxlaWQuYXBwbGUuY29tIiwiZXhwIjoxNzM1Mjg4MDAwLCJpYXQiOjE3MzUyODQ0MDAsImp0aSI6IjEyMzQ1Njc4OTAtYWJjZGVmZ2hpamsifQ.signature",
            "profile": {
                "paid_access_levels": {
                    "premium": {
                        "activated_at": "2025-12-26T13:36:09.931000+0000",
                        "expires_at": "2025-12-26T13:41:09.549000+0000",
                        "id": "premium",
                        "is_active": true,
                        "is_in_grace_period": false,
                        "is_lifetime": false,
                        "is_refund": false,
                        "renewed_at": "2025-12-26T13:36:09.931000+0000",
                        "store": "app_store",
                        "vendor_product_id": "yearly.premium.6999",
                        "will_renew": true
                    }
                },
                "custom_attributes": {},
                "is_test_user": false,
                "non_subscriptions": {},
                "profile_id": "cbdabead-697c-4804-9ea5-7ccaa83411c7",
                "subscriptions": {
                    "yearly.premium.6999": {
                        "activated_at": "2025-12-26T13:36:09.931000+0000",
                        "expires_at": "2025-12-26T13:41:09.549000+0000",
                        "is_active": true,
                        "is_in_grace_period": false,
                        "is_lifetime": false,
                        "is_refund": false,
                        "is_sandbox": true,
                        "renewed_at": "2025-12-26T13:36:09.931000+0000",
                        "store": "app_store",
                        "vendor_original_transaction_id": "1000000123456789",
                        "vendor_product_id": "yearly.premium.6999",
                        "vendor_transaction_id": "1000000123456789",
                        "will_renew": true
                    }
                },
                "segment_hash": "not implemented",
                "timestamp": -1
            }
        },
        "id": "flow_view_did_finish_purchase"
    }"""

    const val ANDROID_FLOW_PURCHASE_COMPLETED_SUCCESS = """{
        "view": {
            "id": "88df97f8-ca94-43a4-bd4a-1749a89988e8",
            "placement_id": "AdaptyRnSdkExample1",
            "variation_id": "a24a2d05-93fe-4bcc-a76e-eef7690a436c"
        },
        "product": {
            "access_level_id": "premium",
            "localized_description": "sdfg",
            "localized_title": "sdfg",
            "payload_data": "eyJjdXJyZW5jeV9jb2RlIjoiRVVSIiwicHJpY2VfYW1vdW50X21pY3JvcyI6MTE5OTAwMDAsInN1\nYnNjcmlwdGlvbl9kYXRhIjp7ImJhc2VfcGxhbl9pZCI6IndlZWtseS1wcmVtaXVtLTU5OS1iYXNl\nIiwib2ZmZXJfaWQiOm51bGx9LCJ0eXBlIjoic3VicyJ9\n",
            "paywall_ab_test_name": "AdaptyRnSdkExample1",
            "paywall_name": "AdaptyRnSdkExample1",
            "price": {"amount": 11.99, "currency_code": "EUR", "currency_symbol": "€", "localized_string": "€11.99"},
            "product_type": "weekly",
            "subscription": {
                "base_plan_id": "weekly-premium-599-base",
                "localized_period": "1 week",
                "offer_id": "intro-pay-up-front-weekly-premium",
                "offer_tags": [],
                "renewal_type": "autorenewable",
                "period": {"number_of_units": 1, "unit": "week"}
            },
            "paywall_variation_id": "a24a2d05-93fe-4bcc-a76e-eef7690a436c",
            "vendor_product_id": "weekly.premium.599",
            "web_purchase_url": "http://paywalls-14c3d623-2f3a-455a-aa86-ef83dff6913b.fnlfx.com/trest2",
            "paywall_product_index": 0,
            "adapty_product_id": "b136422f-8153-402a-afbb-986929c68f6a"
        },
        "purchased_result": {
            "type": "success",
            "google_purchase_token": "abcdefghijklmnopqrs.AO-J1Oy0BKdJa02G4rK5G7jxhSbdajFmsy3FSHTqLUwE1rApPKMSJaY_gZg6aIVgxPO10_GRD94ZCSKvoAp3EkqDLRLQ45W7-Q",
            "profile": {
                "paid_access_levels": {
                    "premium": {
                        "activated_at": "2025-12-26T13:36:09.931000+0000",
                        "expires_at": "2025-12-26T13:41:09.549000+0000",
                        "id": "premium",
                        "is_active": true,
                        "is_in_grace_period": false,
                        "is_lifetime": false,
                        "is_refund": false,
                        "renewed_at": "2025-12-26T13:36:09.931000+0000",
                        "store": "play_store",
                        "vendor_product_id": "weekly.premium.599",
                        "will_renew": true
                    }
                },
                "custom_attributes": {},
                "is_test_user": false,
                "non_subscriptions": {},
                "profile_id": "cbdabead-697c-4804-9ea5-7ccaa83411c7",
                "subscriptions": {
                    "weekly.premium.599": {
                        "activated_at": "2025-12-26T13:36:09.931000+0000",
                        "expires_at": "2025-12-26T13:41:09.549000+0000",
                        "is_active": true,
                        "is_in_grace_period": false,
                        "is_lifetime": false,
                        "is_refund": false,
                        "is_sandbox": true,
                        "renewed_at": "2025-12-26T13:36:09.931000+0000",
                        "store": "play_store",
                        "vendor_original_transaction_id": "GPA.3338-3241-1006-23335",
                        "vendor_product_id": "weekly.premium.599",
                        "vendor_transaction_id": "GPA.3338-3241-1006-23335",
                        "will_renew": true
                    }
                },
                "segment_hash": "not implemented",
                "timestamp": -1
            }
        },
        "id": "flow_view_did_finish_purchase"
    }"""

    const val FLOW_ANALYTIC_EVENT = """{
        "id": "flow_view_did_receive_analytic_event",
        "view": $FLOW_VIEW,
        "name": "paywall_shown",
        "params": {"source": "onboarding"}
    }"""

    const val FLOW_APP_REVIEW_REQUEST = """{"id": "flow_view_did_request_app_review", "view": $FLOW_VIEW}"""

    // =========================================================================
    // Onboarding view events
    // =========================================================================

    const val ONBOARDING_VIEW_ID = "C2ECBFB4-5ADA-4E42-B129-49A7977175F3"

    private const val ONBOARDING_VIEW = """{
        "id": "$ONBOARDING_VIEW_ID",
        "variation_id": "d7e60b9e-453a-42a1-8e80-145b3740cbbb",
        "placement_id": "test_placement"
    }"""

    private const val ONBOARDING_META = """{
        "onboarding_id": "5e8e68b1-2696-4a5d-8069-4a5f9f4ac022",
        "screen_cid": "bGn6r0Fo",
        "screen_index": 0,
        "total_screens": 18
    }"""

    const val ONBOARDING_DID_FINISH_LOADING =
        """{"id": "onboarding_did_finish_loading", "view": $ONBOARDING_VIEW, "meta": $ONBOARDING_META}"""

    const val ONBOARDING_ANALYTICS_WITH_ELEMENT_ID = """{
        "id": "onboarding_on_analytics_action",
        "view": $ONBOARDING_VIEW,
        "meta": $ONBOARDING_META,
        "event": {"name": "button_clicked", "element_id": "continue_button"}
    }"""

    private fun stateUpdated(screenIndex: Int, action: String) = """{
        "id": "onboarding_on_state_updated_action",
        "view": $ONBOARDING_VIEW,
        "meta": {
            "onboarding_id": "5e8e68b1-2696-4a5d-8069-4a5f9f4ac022",
            "screen_cid": "any",
            "screen_index": $screenIndex,
            "total_screens": 18
        },
        "action": $action
    }"""

    val ONBOARDING_STATE_UPDATED_EMAIL_INPUT = stateUpdated(
        12,
        """{"element_id": "email", "element_type": "input", "value": {"type": "email", "value": "test@example.com"}}"""
    )

    val ONBOARDING_STATE_UPDATED_NUMBER_INPUT = stateUpdated(
        13,
        """{"element_id": "age", "element_type": "input", "value": {"type": "number", "value": 25}}"""
    )

    val ONBOARDING_STATE_UPDATED_MULTI_SELECT_EMPTY = stateUpdated(
        5,
        """{"value": [], "element_id": "goal", "element_type": "multi_select"}"""
    )

    val ONBOARDING_STATE_UPDATED_DATE_PICKER_PARTIAL = stateUpdated(
        14,
        """{"element_id": "birth_year", "element_type": "date_picker", "value": {"year": 1995}}"""
    )
}
