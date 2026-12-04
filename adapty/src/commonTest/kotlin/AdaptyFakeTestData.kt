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
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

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
            isTestUser = false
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

    /**
     * A yearly subscription as a newer native SDK could send it: by default every store value
     * (offer type, payment mode, period unit, renewal type) is one this SDK version doesn't know.
     */
    fun getFutureStoreValuesProductJson(
        offerType: String = "future_offer",
        paymentMode: String = "future_mode",
        periodUnit: String = "decade",
        renewalType: String = "future_renewal",
    ): JsonObject = buildJsonObject {
        put("vendor_product_id", "com.app.yearly")
        put("adapty_product_id", "adapty-yearly")
        put("access_level_id", "premium")
        put("product_type", "annual")
        put("paywall_product_index", 0)
        put("paywall_variation_id", VARIATION_ID)
        put("paywall_ab_test_name", "ab-test")
        put("paywall_name", "Paywall")
        put("localized_description", "Premium for a year")
        put("localized_title", "Premium")
        putJsonObject("price") {
            put("amount", 119.88)
            put("currency_code", "EUR")
            put("localized_string", "119,88 €")
        }
        putJsonObject("subscription") {
            putJsonObject("period") {
                put("unit", periodUnit)
                put("number_of_units", 1)
            }
            put("renewal_type", renewalType)
            putJsonObject("offer") {
                putJsonObject("offer_identifier") {
                    put("id", "future-offer-id")
                    put("type", offerType)
                }
                putJsonArray("phases") {
                    addJsonObject {
                        putJsonObject("price") {
                            put("amount", 0)
                            put("currency_code", "EUR")
                            put("localized_string", "0,00 €")
                        }
                        put("number_of_periods", 1)
                        put("payment_mode", paymentMode)
                        putJsonObject("subscription_period") {
                            put("unit", "week")
                            put("number_of_units", 1)
                        }
                    }
                }
            }
        }
    }
}
