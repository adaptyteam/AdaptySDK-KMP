import com.adapty.kmp.internal.AdaptyImpl
import com.adapty.kmp.isAndroidPlatform
import com.adapty.kmp.internal.plugin.constants.AdaptyPluginMethod
import com.adapty.kmp.internal.plugin.request.AdaptyGetOnboardingForDefaultAudienceRequest
import com.adapty.kmp.internal.plugin.request.AdaptyGetOnboardingRequest
import com.adapty.kmp.internal.plugin.request.AdaptyGetFlowForDefaultAudienceRequest
import com.adapty.kmp.internal.plugin.request.AdaptyGetPaywallProductsRequest
import com.adapty.kmp.internal.plugin.request.AdaptyGetFlowRequest
import com.adapty.kmp.internal.plugin.request.AdaptyIosUpdateCollectingRefundDataRequest
import com.adapty.kmp.internal.plugin.request.AdaptyIosUpdateRefundPreferenceRequest
import com.adapty.kmp.internal.plugin.request.AdaptyLogShowFlowRequest
import com.adapty.kmp.internal.plugin.request.AdaptyMakePurchaseRequest
import com.adapty.kmp.internal.plugin.request.AdaptyPaywallFetchPolicyRequest
import com.adapty.kmp.internal.plugin.request.AdaptyPreloadFlowsForDefaultAudienceRequest
import com.adapty.kmp.internal.plugin.request.AdaptyPreloadFlowsRequest
import com.adapty.kmp.internal.plugin.request.AdaptyReportTransactionRequest
import com.adapty.kmp.internal.plugin.request.AdaptySetIntegrationIdentifierRequest
import com.adapty.kmp.internal.plugin.request.AdaptyShowStoreMessagesRequest
import com.adapty.kmp.internal.plugin.request.AdaptyMakePromotedPurchaseRequest
import com.adapty.kmp.internal.plugin.request.AdaptyUpdateExternalAttributionRequest
import com.adapty.kmp.internal.plugin.request.asAdaptyPromotedProductRequest
import com.adapty.kmp.internal.plugin.request.AdaptyWebPaywallRequest
import com.adapty.kmp.internal.plugin.request.AdaptyWebPresentationRequest
import com.adapty.kmp.internal.plugin.request.asAdaptyPaywallProductRequest
import com.adapty.kmp.internal.plugin.request.asAdaptyFlowRequest
import com.adapty.kmp.internal.plugin.request.asAdaptyFlowPaywallRequest
import com.adapty.kmp.internal.plugin.request.asAdaptyPurchaseParametersRequest
import com.adapty.kmp.internal.plugin.request.toAdaptyCustomAttributesRequest
import com.adapty.kmp.internal.utils.jsonInstance
import com.adapty.kmp.models.AdaptyAndroidSubscriptionUpdateParameters
import com.adapty.kmp.models.AdaptyAndroidSubscriptionUpdateReplacementMode
import com.adapty.kmp.models.AdaptyConfig
import com.adapty.kmp.models.AdaptyError
import com.adapty.kmp.models.AdaptyExternalAttributionProvider
import com.adapty.kmp.models.AdaptyErrorCode
import com.adapty.kmp.models.AdaptyFlow
import com.adapty.kmp.models.AdaptyInstallationStatus
import com.adapty.kmp.models.AdaptyInstallationStatusDetermined
import com.adapty.kmp.models.AdaptyInstallationStatusNotAvailable
import com.adapty.kmp.models.AdaptyInstallationStatusNotDetermined
import com.adapty.kmp.models.AdaptyIosRefundPreference
import com.adapty.kmp.models.AdaptyLogLevel
import com.adapty.kmp.models.AdaptyPaywallFetchPolicy
import com.adapty.kmp.models.AdaptyPaywallProduct
import com.adapty.kmp.models.AdaptyPeriodUnit
import com.adapty.kmp.models.AdaptyPrice
import com.adapty.kmp.models.AdaptyProfile
import com.adapty.kmp.models.AdaptyProfileParameters
import com.adapty.kmp.models.AdaptyPurchaseParameters
import com.adapty.kmp.models.AdaptyRefundPreference
import com.adapty.kmp.models.AdaptyRefundSaverSettings
import com.adapty.kmp.models.AdaptyRenewalType
import com.adapty.kmp.models.AdaptyResult
import com.adapty.kmp.models.AdaptyStoreMessagesHandling
import com.adapty.kmp.models.AdaptySubscriptionPeriod
import com.adapty.kmp.models.AdaptyWebPresentation
import com.adapty.kmp.models.fold
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonArray
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds


class AdaptyImplTest {

    private lateinit var fakeAdaptyPlugin: FakeAdaptyPlugin
    private lateinit var adaptyImpl: AdaptyImpl


    @BeforeTest
    fun setUp() {
        fakeAdaptyPlugin = FakeAdaptyPlugin()
        adaptyImpl = AdaptyImpl(
            adaptyPlugin = fakeAdaptyPlugin,
            appMainScope = TestScope()
        )
    }

    @Test
    fun `activate method - verify request json and handle success and error`() = runTest {
        val config = AdaptyConfig.Builder(AdaptyFakeTestData.API_KEY)
            .withObserverMode(false)
            .withCustomerUserId(AdaptyFakeTestData.CUSTOMER_USER_ID)
            .withIpAddressCollectionDisabled(false)
            .withGoogleAdvertisingIdCollectionDisabled(false)
            .withAppleIdfaCollectionDisabled(false)
            .withServerCluster(AdaptyConfig.ServerCluster.EU)
            .withLogLevel(AdaptyLogLevel.DEBUG)
            .withActivateUI(false)
            .withStoreMessagesHandling(AdaptyStoreMessagesHandling.MANUAL)
            .build()



        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.activate(config) },
            method = AdaptyPluginMethod.ACTIVATE,
            param = config,
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `activate method - store messages handling is omitted when not set and sent as auto`() = runTest {
        fakeAdaptyPlugin.simulateSuccessResponse()
        mapOf(
            null to null,
            AdaptyStoreMessagesHandling.AUTO to JsonPrimitive("auto"),
        ).forEach { (handling, expected) ->
            val builder = AdaptyConfig.Builder(AdaptyFakeTestData.API_KEY)
            handling?.let { builder.withStoreMessagesHandling(it) }
            adaptyImpl.activate(builder.build())

            val configuration = jsonInstance
                .parseToJsonElement(fakeAdaptyPlugin.capturedRequestJsonString ?: "")
                .jsonObject.getValue("configuration").jsonObject
            assertEquals(expected, configuration["store_messages_handling"])
        }
    }

    @Test
    fun `activate method - keeps the level set with setLogLevel unless the configuration sets one`() = runTest {
        fakeAdaptyPlugin.simulateSuccessResponse()
        suspend fun activatedLogLevel(config: AdaptyConfig): JsonElement? {
            adaptyImpl.activate(config)
            return jsonInstance
                .parseToJsonElement(fakeAdaptyPlugin.capturedRequestJsonString ?: "")
                .jsonObject.getValue("configuration").jsonObject["log_level"]
        }
        val withoutLevel = AdaptyConfig.Builder(AdaptyFakeTestData.API_KEY).build()

        assertEquals(JsonPrimitive("info"), activatedLogLevel(withoutLevel))

        adaptyImpl.setLogLevel(AdaptyLogLevel.VERBOSE)
        assertEquals(JsonPrimitive("verbose"), activatedLogLevel(withoutLevel))

        val withLevel = AdaptyConfig.Builder(AdaptyFakeTestData.API_KEY).withLogLevel(AdaptyLogLevel.WARN).build()
        assertEquals(JsonPrimitive("warn"), activatedLogLevel(withLevel))
    }


    @Test
    fun `identify method - verify request and response`() = runTest {
        val customerUserId = AdaptyFakeTestData.CUSTOMER_USER_ID

        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.identify(customerUserId = customerUserId) },
            method = AdaptyPluginMethod.IDENTIFY,
            param = customerUserId,
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `updateProfile method - verify request and response`() = runTest {
        val builder = AdaptyProfileParameters.Builder()
            .withEmail("email@email.com")
            .withPhoneNumber("+18888888888")
            .withFirstName("John")
            .withLastName("Appleseed")
            .withGender(AdaptyProfile.Gender.MALE)
            .withCustomAttribute("custom_attribute_key_string", "custom_attribute_value_string")
            .withCustomAttribute("custom_attribute_key_double", 123.0)
            .withBirthday(AdaptyProfile.Date(1970, 1, 3))

        val adaptyProfileParameters = builder.build()

        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.updateProfile(params = adaptyProfileParameters) },
            method = AdaptyPluginMethod.UPDATE_PROFILE,
            param = adaptyProfileParameters,
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `getProfile method - verify request and response`() = runTest {
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.getProfile() },
            method = AdaptyPluginMethod.GET_PROFILE,
            expectedSuccessData = AdaptyFakeTestData.getProfile()
        )
    }

    @Test
    fun `restorePurchases method - verify request and response`() = runTest {

        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.restorePurchases()
            },
            method = AdaptyPluginMethod.RESTORE_PURCHASES,
            expectedSuccessData = AdaptyFakeTestData.getProfile()
        )
    }

    @Test
    fun `logout method - verify request and response`() = runTest {
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.logout()
            },
            method = AdaptyPluginMethod.LOGOUT,
            param = Unit,
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `setIntegrationIdentifier method - verify request and response`() = runTest {
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.setIntegrationIdentifier(
                    key = AdaptyFakeTestData.INTEGRATION_KEY,
                    value = AdaptyFakeTestData.INTEGRATION_VALUE
                )
            },
            method = AdaptyPluginMethod.SET_INTEGRATION_IDENTIFIER,
            param = AdaptySetIntegrationIdentifierRequest(
                keyValues = mapOf(
                    AdaptyFakeTestData.INTEGRATION_KEY to AdaptyFakeTestData.INTEGRATION_VALUE
                )
            ),
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `getFlow method - verify request and response`() = runTest {
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.getFlow(
                    placementId = AdaptyFakeTestData.PLACEMENT_ID,
                    loadTimeout = 30.seconds,
                    fetchPolicy = AdaptyPaywallFetchPolicy.ReturnCacheDataElseLoad
                )
            },
            method = AdaptyPluginMethod.GET_FLOW,
            param = AdaptyGetFlowRequest(
                placementId = AdaptyFakeTestData.PLACEMENT_ID,
                loadTimeoutInSeconds = 30.0,
                fetchPolicy = AdaptyPaywallFetchPolicyRequest.ReturnCacheDataElseLoad
            ),
            expectedSuccessData = AdaptyFakeTestData.getFlow()
        )
    }

    @Test
    fun `preloadFlows method - verify request and response`() = runTest {
        val placementIds = listOf(AdaptyFakeTestData.PLACEMENT_ID, AdaptyFakeTestData.SECOND_PLACEMENT_ID)
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.preloadFlows(
                    placementIds = placementIds,
                    loadTimeout = 1500.milliseconds
                )
            },
            method = AdaptyPluginMethod.PRELOAD_FLOWS,
            param = AdaptyPreloadFlowsRequest(
                placementIds = placementIds,
                loadTimeoutInSeconds = 1.5
            ),
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `getFlowForDefaultAudience method - verify request and response`() = runTest {
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.getFlowForDefaultAudience(
                    placementId = AdaptyFakeTestData.PLACEMENT_ID,
                    fetchPolicy = AdaptyPaywallFetchPolicy.ReturnCacheDataElseLoad
                )
            },
            method = AdaptyPluginMethod.GET_FLOW_FOR_DEFAULT_AUDIENCE,
            param = AdaptyGetFlowForDefaultAudienceRequest(
                placementId = AdaptyFakeTestData.PLACEMENT_ID,
                fetchPolicy = AdaptyPaywallFetchPolicyRequest.ReturnCacheDataElseLoad
            ),
            expectedSuccessData = AdaptyFakeTestData.getFlow()
        )
    }

    @Test
    fun `preloadFlowsForDefaultAudience method - verify request and response`() = runTest {
        val placementIds = listOf(AdaptyFakeTestData.PLACEMENT_ID, AdaptyFakeTestData.SECOND_PLACEMENT_ID)
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.preloadFlowsForDefaultAudience(placementIds = placementIds) },
            method = AdaptyPluginMethod.PRELOAD_FLOWS_FOR_DEFAULT_AUDIENCE,
            param = AdaptyPreloadFlowsForDefaultAudienceRequest(placementIds = placementIds),
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `getPaywallProducts method - verify request and response`() = runTest {
        val flow = AdaptyFakeTestData.getFlow()
        val paywallProductList = AdaptyFakeTestData.getPaywallProductList()

        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.getPaywallProducts(flow = flow)
            },
            method = AdaptyPluginMethod.GET_PAYWALL_PRODUCTS,
            param = AdaptyGetPaywallProductsRequest(flow = flow.asAdaptyFlowRequest()),
            expectedSuccessData = paywallProductList,
        )
    }

    @Test
    fun `makePurchase method - verify request and response`() = runTest {
        val paywallProduct = AdaptyFakeTestData.getPaywallProductList()[0]
        val isOfferPersonalized = true
        val androidSubscriptionUpdateParameters = AdaptyAndroidSubscriptionUpdateParameters(
            oldSubVendorProductId = "old_vendor_product_id",
            replacementMode = AdaptyAndroidSubscriptionUpdateReplacementMode.CHARGE_FULL_PRICE,
        )
        val parameters = AdaptyPurchaseParameters.Builder()
            .setSubscriptionUpdateParams(androidSubscriptionUpdateParameters)
            .setIsOfferPersonalized(isOfferPersonalized)
            .build()

        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.makePurchase(
                    product = paywallProduct,
                    parameters = parameters
                )
            },
            method = AdaptyPluginMethod.MAKE_PURCHASE,
            param = AdaptyMakePurchaseRequest(
                paywallProduct = paywallProduct.asAdaptyPaywallProductRequest(),
                parameters = parameters.asAdaptyPurchaseParametersRequest()
            ),
            expectedSuccessData = AdaptyFakeTestData.getSuccessPurchaseResult(),
        )
    }

    @Test
    fun `makePurchase method - sends billing plan id next to the subscription offer`() = runTest {
        val product = AdaptyFakeTestData.getPaywallProductList()[0]
        fakeAdaptyPlugin.simulateSuccessResponseForMethod(
            AdaptyPluginMethod.MAKE_PURCHASE,
            AdaptyFakeTestData.getSuccessPurchaseResult()
        )

        adaptyImpl.makePurchase(product = product, parameters = null)
        assertEquals(
            buildJsonObject {
                putJsonObject("pricing_terms") { put("billing_plan_id", "monthly") }
                putJsonObject("offer") {
                    putJsonObject("offer_identifier") {
                        put("id", "intro_offer")
                        put("type", "introductory")
                    }
                }
            },
            fakeAdaptyPlugin.capturedRequestJson.getValue("product").jsonObject["subscription"]
        )

        val productWithoutOffer = product.copy(subscription = product.subscription?.copy(offer = null))
        adaptyImpl.makePurchase(product = productWithoutOffer, parameters = null)
        assertEquals(
            buildJsonObject {
                putJsonObject("pricing_terms") { put("billing_plan_id", "monthly") }
            },
            fakeAdaptyPlugin.capturedRequestJson.getValue("product").jsonObject["subscription"]
        )
    }

    @Test
    fun `makePurchase method - omits pricing terms and subscription when the product has none`() = runTest {
        val androidProduct = AdaptyFakeTestData.getPaywallProductList()[1]
        fakeAdaptyPlugin.simulateSuccessResponseForMethod(
            AdaptyPluginMethod.MAKE_PURCHASE,
            AdaptyFakeTestData.getSuccessPurchaseResult()
        )

        adaptyImpl.makePurchase(product = androidProduct, parameters = null)
        assertEquals(
            buildJsonObject {
                putJsonObject("offer") {
                    putJsonObject("offer_identifier") {
                        put("id", "android_offer")
                        put("type", "promotional")
                    }
                }
            },
            fakeAdaptyPlugin.capturedRequestJson.getValue("product").jsonObject["subscription"]
        )

        val productWithoutPlanOrOffer = androidProduct.copy(
            subscription = androidProduct.subscription?.copy(offer = null)
        )
        adaptyImpl.makePurchase(product = productWithoutPlanOrOffer, parameters = null)
        assertFalse("subscription" in fakeAdaptyPlugin.capturedRequestJson.getValue("product").jsonObject)
    }

    @Test
    fun `makePurchase method - error 1060 maps to BILLING_PLAN_UNAVAILABLE`() = runTest {
        fakeAdaptyPlugin.simulateErrorResponse(
            AdaptyError(code = AdaptyErrorCode.BILLING_PLAN_UNAVAILABLE, message = "Billing plan unavailable")
        )

        val result = adaptyImpl.makePurchase(
            product = AdaptyFakeTestData.getPaywallProductList()[0],
            parameters = null
        )

        assertEquals(1060, AdaptyErrorCode.BILLING_PLAN_UNAVAILABLE.value)
        result.fold(
            onSuccess = { fail("Expected error but got success") },
            onError = { error -> assertEquals(AdaptyErrorCode.BILLING_PLAN_UNAVAILABLE, error.code) }
        )
    }

    @Test
    fun `makePromotedPurchase method - verify request and response`() = runTest {
        if (isAndroidPlatform) return@runTest
        val product = AdaptyFakeTestData.getPromotedProduct()

        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.makePromotedPurchase(product = product) },
            method = AdaptyPluginMethod.MAKE_PROMOTED_PURCHASE,
            param = AdaptyMakePromotedPurchaseRequest(
                product = product.asAdaptyPromotedProductRequest()
            ),
            expectedSuccessData = AdaptyFakeTestData.getSuccessPurchaseResult(),
        )
    }

    @Test
    fun `makePromotedPurchase request - sends purchase intent id and billing plan id`() {
        val request = AdaptyMakePromotedPurchaseRequest(
            product = AdaptyFakeTestData.getPromotedProduct().asAdaptyPromotedProductRequest()
        )
        assertEquals(
            buildJsonObject {
                putJsonObject("product") {
                    put("purchase_intent_id", AdaptyFakeTestData.PURCHASE_INTENT_ID)
                    put("vendor_product_id", AdaptyFakeTestData.PRODUCT_ID)
                    putJsonObject("subscription") {
                        putJsonObject("pricing_terms") { put("billing_plan_id", "monthly") }
                        putJsonObject("offer") {
                            putJsonObject("offer_identifier") {
                                put("id", "intro_offer")
                                put("type", "introductory")
                            }
                        }
                    }
                }
            },
            jsonInstance.encodeToJsonElement(AdaptyMakePromotedPurchaseRequest.serializer(), request)
        )

        val requestWithoutIntent = AdaptyMakePromotedPurchaseRequest(
            product = AdaptyFakeTestData.getPromotedProduct(purchaseIntentId = null)
                .asAdaptyPromotedProductRequest()
        )
        val productJson = jsonInstance.encodeToJsonElement(
            AdaptyMakePromotedPurchaseRequest.serializer(),
            requestWithoutIntent
        ).jsonObject.getValue("product").jsonObject
        assertFalse("purchase_intent_id" in productJson)
    }

    @Test
    fun `makePromotedPurchase method - returns error on Android`() = runTest {
        if (!isAndroidPlatform) return@runTest
        // makePromotedPurchase is iOS-only; on Android it returns an error immediately
        val result = adaptyImpl.makePromotedPurchase(
            product = AdaptyFakeTestData.getPromotedProduct()
        )
        result.fold(
            onSuccess = { fail("Expected error on Android but got success") },
            onError = { error ->
                assertEquals(AdaptyErrorCode.DEVELOPER_ERROR, error.code)
            }
        )
    }

    @Test
    fun `updateExternalAttribution method - verify request and response`() = runTest {

        val attribution = mapOf(
            "status" to "non_organic|organic|unknown",
            "channel" to "Google Ads",
            "campaign" to "Christmas Sale",
            "ad_group" to "ad group",
            "ad_set" to "ad set",
            "creative" to "creative id"
        )

        val provider = AdaptyExternalAttributionProvider.CUSTOM

        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.updateExternalAttribution(attribution = attribution, provider = provider)
            },
            method = AdaptyPluginMethod.UPDATE_EXTERNAL_ATTRIBUTION,
            param = AdaptyUpdateExternalAttributionRequest(
                attribution = jsonInstance.encodeToString(attribution.toAdaptyCustomAttributesRequest()),
                provider = provider.value
            ),
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `reportTransaction method - verify request and response`() = runTest {
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.reportTransaction(
                    transactionId = AdaptyFakeTestData.TRANSACTION_ID,
                    variationId = AdaptyFakeTestData.VARIATION_ID,
                    appleJwsTransaction = AdaptyFakeTestData.APPLE_JWS_TRANSACTION
                )
            },
            method = AdaptyPluginMethod.REPORT_TRANSACTION,
            param = AdaptyReportTransactionRequest(
                transactionId = AdaptyFakeTestData.TRANSACTION_ID,
                variationId = AdaptyFakeTestData.VARIATION_ID,
                // iOS only: not sent on Android
                appleJwsTransaction = AdaptyFakeTestData.APPLE_JWS_TRANSACTION.takeUnless { isAndroidPlatform },
            ),
            expectedSuccessData = Unit,
        )
    }

    @Test
    fun `setFallBack method - verify request and response`() = runTest {
        val assetId = AdaptyFakeTestData.ASSET_ID
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.setFallback(assetId = assetId)
            },
            method = AdaptyPluginMethod.SET_FALLBACK,
            param = assetId,
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `logShowFlow method - verify request and response`() = runTest {
        val flow = AdaptyFakeTestData.getFlow()
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.logShowFlow(flow = flow)
            },
            method = AdaptyPluginMethod.LOG_SHOW_FLOW,
            param = AdaptyLogShowFlowRequest(flow = flow.asAdaptyFlowRequest()),
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `logShowFlow method - sends product reference pricing terms back unchanged`() = runTest {
        val nativeProduct = AdaptyFakeTestData.getFlowRequestResponse().variations.single().products.single()
        fakeAdaptyPlugin.simulateSuccessResponse()

        adaptyImpl.logShowFlow(flow = AdaptyFakeTestData.getFlow())

        val expectedProduct = buildJsonObject {
            nativeProduct.flowProductId?.let { put("flow_product_id", it) }
            put("vendor_product_id", nativeProduct.vendorProductId)
            put("adapty_product_id", nativeProduct.adaptyProductId)
            put("product_type", nativeProduct.productType)
            put("access_level_id", nativeProduct.accessLevelId)
            nativeProduct.basePlanId?.let { put("base_plan_id", it) }
            nativeProduct.offerId?.let { put("offer_id", it) }
            nativeProduct.pricingTerms?.let { pricingTerms ->
                putJsonArray("pricing_terms") {
                    pricingTerms.forEach { terms ->
                        addJsonObject {
                            put("billing_plan_id", terms.billingPlanId)
                            terms.promotionalOfferId?.let { put("promotional_offer_id", it) }
                            terms.winBackOfferId?.let { put("win_back_offer_id", it) }
                        }
                    }
                }
            }
        }
        val sentProducts = fakeAdaptyPlugin.capturedRequestJson.getValue("flow").jsonObject
            .getValue("variations").jsonArray.single().jsonObject
            .getValue("products")
        assertEquals(buildJsonArray { add(expectedProduct) }, sentProducts)
    }

    @Test
    fun `getCurrentInstallationStatus method - verify request and response`() = runTest {
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.getCurrentInstallationStatus() },
            method = AdaptyPluginMethod.GET_CURRENT_INSTALLATION_STATUS,
            expectedSuccessData = AdaptyInstallationStatusNotDetermined,
            onSuccess = { actual ->
                assertEquals(AdaptyInstallationStatusNotDetermined, actual)
            }
        )
    }

    @Test
    fun `isActivated method - verify request and response`() = runTest {
        // Simulate success with true
        fakeAdaptyPlugin.simulateSuccessResponseForMethod(
            AdaptyPluginMethod.IS_ACTIVATED, true
        )
        val resultTrue = adaptyImpl.isActivated()
        assertEquals(
            AdaptyPluginMethod.IS_ACTIVATED.methodName,
            fakeAdaptyPlugin.capturedRequestMethodName
        )
        assertTrue(resultTrue)

        // Simulate success with false
        fakeAdaptyPlugin.simulateSuccessResponseForMethod(
            AdaptyPluginMethod.IS_ACTIVATED, false
        )
        val resultFalse = adaptyImpl.isActivated()
        assertFalse(resultFalse)
    }

    @Test
    fun `getOnboarding method - verify request and response`() = runTest {
        val onboarding = AdaptyFakeTestData.getOnboarding()
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.getOnboarding(
                    placementId = AdaptyFakeTestData.PLACEMENT_ID,
                    locale = AdaptyFakeTestData.LOCALE,
                    loadTimeout = 30.seconds,
                    fetchPolicy = AdaptyPaywallFetchPolicy.ReturnCacheDataElseLoad
                )
            },
            method = AdaptyPluginMethod.GET_ONBOARDING,
            param = AdaptyGetOnboardingRequest(
                placementId = AdaptyFakeTestData.PLACEMENT_ID,
                locale = AdaptyFakeTestData.LOCALE,
                loadTimeoutInSeconds = 30.0,
                fetchPolicy = AdaptyPaywallFetchPolicyRequest.ReturnCacheDataElseLoad
            ),
            expectedSuccessData = onboarding
        )
    }

    @Test
    fun `getOnboardingForDefaultAudience method - verify request and response`() = runTest {
        val onboarding = AdaptyFakeTestData.getOnboarding()
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.getOnboardingForDefaultAudience(
                    placementId = AdaptyFakeTestData.PLACEMENT_ID,
                    locale = AdaptyFakeTestData.LOCALE,
                    fetchPolicy = AdaptyPaywallFetchPolicy.ReturnCacheDataElseLoad
                )
            },
            method = AdaptyPluginMethod.GET_ONBOARDING_FOR_DEFAULT_AUDIENCE,
            param = AdaptyGetOnboardingForDefaultAudienceRequest(
                placementId = AdaptyFakeTestData.PLACEMENT_ID,
                locale = AdaptyFakeTestData.LOCALE,
                fetchPolicy = AdaptyPaywallFetchPolicyRequest.ReturnCacheDataElseLoad
            ),
            expectedSuccessData = onboarding
        )
    }

    @Test
    fun `createWebPaywallUrl method - verify request and response`() = runTest {
        val flowPaywall = AdaptyFakeTestData.getFlow().paywalls.first()
        val expectedUrl = "https://pay.adapty.io/test"
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.createWebPaywallUrl(flowPaywall = flowPaywall)
            },
            method = AdaptyPluginMethod.CREATE_WEB_PAYWALL_URL,
            param = AdaptyWebPaywallRequest.fromPaywall(flowPaywall.asAdaptyFlowPaywallRequest()),
            expectedSuccessData = expectedUrl,
        )
    }

    @Test
    fun `createWebPaywallUrl with product method - verify request and response`() = runTest {
        val product = AdaptyFakeTestData.getPaywallProductList()[0]
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.createWebPaywallUrl(product = product)
            },
            method = AdaptyPluginMethod.CREATE_WEB_PAYWALL_URL,
            param = AdaptyWebPaywallRequest.fromPaywallProduct(product.asAdaptyPaywallProductRequest()),
            expectedSuccessData = "https://pay.adapty.io/test",
        )
        assertEquals(
            buildJsonObject { put("billing_plan_id", "monthly") },
            fakeAdaptyPlugin.capturedRequestJson.getValue("product").jsonObject
                .getValue("subscription").jsonObject["pricing_terms"]
        )
    }

    @Test
    fun `openWebPaywall method - verify request and response`() = runTest {
        val flowPaywall = AdaptyFakeTestData.getFlow().paywalls.first()
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.openWebPaywall(
                    flowPaywall = flowPaywall,
                    openIn = AdaptyWebPresentation.IN_APP_BROWSER
                )
            },
            method = AdaptyPluginMethod.OPEN_WEB_PAYWALL,
            param = AdaptyWebPaywallRequest.fromPaywall(
                paywall = flowPaywall.asAdaptyFlowPaywallRequest(),
                webPresentationRequest = AdaptyWebPresentationRequest.IN_APP_BROWSER
            ),
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `openWebPaywall with product method - verify request and response`() = runTest {
        val product = AdaptyFakeTestData.getPaywallProductList()[0]
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl.openWebPaywall(
                    product = product,
                    openIn = AdaptyWebPresentation.IN_APP_BROWSER
                )
            },
            method = AdaptyPluginMethod.OPEN_WEB_PAYWALL,
            param = AdaptyWebPaywallRequest.fromPaywallProduct(
                product = product.asAdaptyPaywallProductRequest(),
                webPresentationRequest = AdaptyWebPresentationRequest.IN_APP_BROWSER
            ),
            expectedSuccessData = Unit
        )
        assertEquals(
            buildJsonObject { put("billing_plan_id", "monthly") },
            fakeAdaptyPlugin.capturedRequestJson.getValue("product").jsonObject
                .getValue("subscription").jsonObject["pricing_terms"]
        )
    }

    @Test
    fun `presentCodeRedemptionSheet method - verify request and response`() = runTest {
        if (isAndroidPlatform) return@runTest
        fakeAdaptyPlugin.simulateSuccessResponse()

        assertIs<AdaptyResult.Success<Unit>>(adaptyImpl.presentCodeRedemptionSheet())
        assertEquals(
            AdaptyPluginMethod.PRESENT_CODE_REDEMPTION_SHEET.methodName,
            fakeAdaptyPlugin.capturedRequestMethodName
        )
        assertEquals(buildJsonObject {}, fakeAdaptyPlugin.capturedRequestJson)
    }

    @Test
    fun `presentCodeRedemptionSheet method - returns error on Android`() = runTest {
        if (!isAndroidPlatform) return@runTest
        // presentCodeRedemptionSheet is iOS-only; on Android it returns an error immediately
        val result = adaptyImpl.presentCodeRedemptionSheet()
        result.fold(
            onSuccess = { fail("Expected error on Android but got success") },
            onError = { error ->
                assertEquals(AdaptyErrorCode.DEVELOPER_ERROR, error.code)
            }
        )
    }

    @Test
    fun `updateRefundPreference method - returns error on Android`() = runTest {
        if (!isAndroidPlatform) return@runTest
        // updateRefundPreference is iOS-only; on Android it returns an error immediately
        val result = adaptyImpl.updateRefundPreference(
            preference = AdaptyRefundPreference.NO_PREFERENCE
        )
        result.fold(
            onSuccess = { fail("Expected error on Android but got success") },
            onError = { error ->
                assertEquals(AdaptyErrorCode.DEVELOPER_ERROR, error.code)
            }
        )
    }

    @Test
    fun `updateCollectingRefundDataConsent method - returns error on Android`() = runTest {
        if (!isAndroidPlatform) return@runTest
        // updateCollectingRefundDataConsent is iOS-only; on Android it returns an error immediately
        val result = adaptyImpl.updateCollectingRefundDataConsent(consent = true)
        result.fold(
            onSuccess = { fail("Expected error on Android but got success") },
            onError = { error ->
                assertEquals(AdaptyErrorCode.DEVELOPER_ERROR, error.code)
            }
        )
    }

    @Test
    fun `getServerRefundSaverSettings method - verify request and response`() = runTest {
        if (isAndroidPlatform) return@runTest
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.getServerRefundSaverSettings() },
            method = AdaptyPluginMethod.GET_SERVER_REFUND_SAVER_SETTINGS,
            expectedSuccessData = AdaptyFakeTestData.getRefundSaverSettings()
        )
    }

    @Test
    fun `getServerRefundSaverSettings method - decodes absent consent and unknown preference`() = runTest {
        if (isAndroidPlatform) return@runTest
        fakeAdaptyPlugin.simulateRawResponse(AdaptyFakeTestData.GET_SERVER_REFUND_SAVER_SETTINGS_RESPONSE_WITHOUT_CONSENT)

        val result = adaptyImpl.getServerRefundSaverSettings()

        assertIs<AdaptyResult.Success<AdaptyRefundSaverSettings>>(result)
        assertEquals(
            AdaptyRefundSaverSettings(
                collectingRefundDataConsent = null,
                appDefaultCollectingRefundDataConsent = true,
                refundPreference = AdaptyRefundPreference(AdaptyFakeTestData.UNKNOWN_REFUND_PREFERENCE),
            ),
            result.value
        )
    }

    @Test
    fun `getServerRefundSaverSettings method - returns error on Android`() = runTest {
        if (!isAndroidPlatform) return@runTest
        val result = adaptyImpl.getServerRefundSaverSettings()
        result.fold(
            onSuccess = { fail("Expected error on Android but got success") },
            onError = { error ->
                assertEquals(AdaptyErrorCode.DEVELOPER_ERROR, error.code)
            }
        )
        assertNull(fakeAdaptyPlugin.capturedRequestMethodName)
    }

    @Test
    fun `getPendingStoreMessageTypes method - verify request and response`() = runTest {
        if (isAndroidPlatform) return@runTest
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                when (val result = adaptyImpl.getPendingStoreMessageTypes()) {
                    is AdaptyResult.Success -> AdaptyResult.Success(result.value ?: fail("Expected types on iOS"))
                    is AdaptyResult.Error -> result
                }
            },
            method = AdaptyPluginMethod.GET_PENDING_STORE_MESSAGE_TYPES,
            expectedSuccessData = AdaptyFakeTestData.getStoreMessageTypes()
        )
    }

    @Test
    fun `getPendingStoreMessageTypes method - returns null on Android without calling native`() = runTest {
        if (!isAndroidPlatform) return@runTest
        val result = adaptyImpl.getPendingStoreMessageTypes()

        assertEquals(AdaptyResult.Success(null), result)
        assertNull(fakeAdaptyPlugin.capturedRequestMethodName)
    }

    @Test
    fun `showStoreMessages method - verify request and response`() = runTest {
        if (isAndroidPlatform) return@runTest
        val types = AdaptyFakeTestData.getStoreMessageTypes()
        // null filter is omitted (show all), an empty filter is sent as [] (show none)
        listOf(null, emptyList(), types).forEach { filter ->
            fakeAdaptyPlugin.verifyApiCallResultBehavior(
                apiCall = { adaptyImpl.showStoreMessages(iosFilter = filter) },
                method = AdaptyPluginMethod.SHOW_STORE_MESSAGES,
                param = AdaptyShowStoreMessagesRequest(filter = filter?.map { it.value }),
                expectedSuccessData = Unit
            )
        }
    }

    @Test
    fun `showStoreMessages method - maps store message error codes`() = runTest {
        if (isAndroidPlatform) return@runTest
        listOf(
            3201 to AdaptyErrorCode.OPERATION_IN_PROGRESS,
            3202 to AdaptyErrorCode.RESOLVER_FAILURE,
        ).forEach { (rawCode, expectedCode) ->
            assertEquals(rawCode, expectedCode.value)
            val error = AdaptyError(code = expectedCode, message = "message", detail = "detail")
            fakeAdaptyPlugin.simulateErrorResponse(error)

            val result = adaptyImpl.showStoreMessages()

            assertEquals(AdaptyResult.Error(error), result)
        }
    }

    @Test
    fun `showStoreMessages method - does not send the iOS filter on Android`() = runTest {
        if (!isAndroidPlatform) return@runTest
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = {
                adaptyImpl
                    .showStoreMessages(iosFilter = AdaptyFakeTestData.getStoreMessageTypes())
            },
            method = AdaptyPluginMethod.SHOW_STORE_MESSAGES,
            param = AdaptyShowStoreMessagesRequest(filter = null),
            expectedSuccessData = Unit
        )
    }

    @Test
    fun `setLogLevel method - verify request is sent`() = runTest {
        adaptyImpl.setLogLevel(AdaptyLogLevel.DEBUG)

        assertEquals(
            AdaptyPluginMethod.SET_LOG_LEVEL.methodName,
            fakeAdaptyPlugin.capturedRequestMethodName
        )
    }

    @Test
    fun `native error codes decode, an unknown code becomes UNKNOWN with message and detail`() = runTest {
        fakeAdaptyPlugin.simulateRawResponse("""{"error":{"adapty_code":3020,"message":"Logout cannot be called for an unidentified user"}}""")
        val known = adaptyImpl.logout()
        assertIs<AdaptyResult.Error>(known)
        assertEquals(AdaptyErrorCode.UNIDENTIFIED_USER_LOGOUT, known.error.code)

        fakeAdaptyPlugin.simulateRawResponse("""{"error":{"adapty_code":9999,"message":"Future error","detail":"d"}}""")
        val unknown = adaptyImpl.logout()
        assertIs<AdaptyResult.Error>(unknown)
        assertEquals(AdaptyErrorCode.UNKNOWN, unknown.error.code)
        assertEquals("Future error", unknown.error.message)
        assertEquals("d", unknown.error.detail)
    }

    @Test
    fun `getFlow method - remote config values inside arrays and nested objects keep their types`() = runTest {
        val data = buildJsonObject {
            putJsonObject("nested") { putJsonArray("items") { add(1); add(2); add(3) } }
            putJsonArray("mixed") {
                add(3_000_000_000L)
                add(1.5)
                add(true)
                add("1")
                add(JsonNull)
                addJsonObject { put("n", 2) }
                addJsonArray { add(false) }
            }
            put("top", 7)
        }
        val flow = jsonInstance.encodeToJsonElement(AdaptyFakeTestData.getFlowRequestResponse()).jsonObject
        fakeAdaptyPlugin.simulateRawResponse(
            buildJsonObject {
                put("success", JsonObject(flow + ("remote_configs" to buildJsonArray {
                    addJsonObject {
                        put("lang", "en")
                        put("data", data.toString())
                    }
                })))
            }.toString()
        )

        val result = adaptyImpl.getFlow(placementId = AdaptyFakeTestData.PLACEMENT_ID)

        assertIs<AdaptyResult.Success<AdaptyFlow>>(result)
        assertEquals(
            mapOf(
                "nested" to mapOf("items" to listOf(1, 2, 3)),
                "mixed" to listOf(3_000_000_000L, 1.5, true, "1", null, mapOf("n" to 2), listOf(false)),
                "top" to 7,
            ),
            result.value.remoteConfigs.single().dataMap
        )
    }

    @Test
    fun `malformed native responses return an internal plugin error instead of throwing`() = runTest {
        listOf(
            "not json",
            buildJsonArray {}.toString(),
            buildJsonObject {}.toString(),
            buildJsonObject { putJsonObject("success") { put("profile_id", 42) } }.toString(),
        ).forEach { response ->
            fakeAdaptyPlugin.simulateRawResponse(response, matchesContract = false)
            val result = adaptyImpl.getProfile()
            assertIs<AdaptyResult.Error>(result, response)
            assertEquals(AdaptyErrorCode.INTERNAL_PLUGIN_ERROR, result.error.code, response)
        }

        fakeAdaptyPlugin.simulateRawResponse(installationStatusResponse(installTime = "yesterday"), matchesContract = false)
        val installation = adaptyImpl.getCurrentInstallationStatus()
        assertIs<AdaptyResult.Error>(installation)
        assertEquals(AdaptyErrorCode.INTERNAL_PLUGIN_ERROR, installation.error.code)
    }

    @Test
    fun `updateExternalAttribution method - nested maps and lists are sent as JSON`() = runTest {
        fakeAdaptyPlugin.simulateSuccessResponse()

        adaptyImpl.updateExternalAttribution(
            attribution = mapOf(
                "network" to "qa",
                "nested" to mapOf("n" to 1, "items" to listOf(1, 2, 3)),
            ),
            provider = AdaptyExternalAttributionProvider.ADJUST
        )

        val sentAttribution = fakeAdaptyPlugin.capturedRequestJson.getValue("attribution").jsonPrimitive.content
        assertEquals(
            buildJsonObject {
                put("network", "qa")
                putJsonObject("nested") {
                    put("n", 1)
                    putJsonArray("items") { add(1); add(2); add(3) }
                }
            },
            jsonInstance.parseToJsonElement(sentAttribution)
        )
    }

    @Test
    fun `updateExternalAttribution method - non-JSON values return wrong parameter without calling native`() = runTest {
        listOf<Any>(Double.NaN, Any()).forEach { value ->
            val result = adaptyImpl.updateExternalAttribution(
                attribution = mapOf("network" to "qa", "value" to value),
                provider = AdaptyExternalAttributionProvider.ADJUST
            )

            assertIs<AdaptyResult.Error>(result)
            assertEquals(AdaptyErrorCode.WRONG_PARAMETER, result.error.code)
            assertNull(fakeAdaptyPlugin.capturedRequestMethodName)
        }
    }

    @Test
    fun `getCurrentInstallationStatus method - install time decodes with any fraction length and a UTC offset`() = runTest {
        listOf(
            "2024-01-15T10:30:00Z",
            "2024-01-15T10:30:00.000Z",
            "2024-01-15T10:30:00.000000+0000",
            "2024-01-15T10:30:00.000+00:00",
        ).forEach { installTime ->
            fakeAdaptyPlugin.simulateRawResponse(installationStatusResponse(installTime), matchesContract = false)
            val result = adaptyImpl.getCurrentInstallationStatus()
            assertIs<AdaptyResult.Success<AdaptyInstallationStatus>>(result, installTime)
            assertEquals(
                LocalDateTime(2024, 1, 15, 10, 30, 0),
                assertIs<AdaptyInstallationStatusDetermined>(result.value).details.installTime,
                installTime
            )
        }
    }

    private fun installationStatusResponse(installTime: String): String = buildJsonObject {
        putJsonObject("success") {
            put("status", "determined")
            putJsonObject("details") {
                put("install_id", "install_abc123")
                put("install_time", installTime)
                put("app_launch_count", 1)
            }
        }
    }.toString()

    @Test
    fun `activate method - forwards adapty attribution enabled`() = runTest {
        fakeAdaptyPlugin.simulateSuccessResponse()

        adaptyImpl.activate(
            AdaptyConfig.Builder(AdaptyFakeTestData.API_KEY).withAdaptyAttributionEnabled(true).build()
        )

        val configuration = fakeAdaptyPlugin.capturedRequestJson.getValue("configuration").jsonObject
        assertEquals(JsonPrimitive(true), configuration["adapty_attribution_enabled"])
    }

    @Test
    fun `getCurrentInstallationStatus method - decodes native samples`() = runTest {
        fakeAdaptyPlugin.simulateRawResponse(AdaptyFakeTestData.GET_CURRENT_INSTALLATION_STATUS_RESPONSE_DETERMINED)
        val determined = adaptyImpl.getCurrentInstallationStatus()
        assertIs<AdaptyResult.Success<AdaptyInstallationStatus>>(determined)
        val status = determined.value
        assertIs<AdaptyInstallationStatusDetermined>(status)
        assertEquals("install_abc123", status.details.installId)
        assertEquals(LocalDateTime(2024, 1, 15, 10, 30, 0), status.details.installTime)
        assertEquals(42, status.details.appLaunchCount)
        assertEquals("test_payload_data", status.details.payload?.jsonString)

        fakeAdaptyPlugin.simulateRawResponse(AdaptyFakeTestData.GET_CURRENT_INSTALLATION_STATUS_RESPONSE_NOT_DETERMINED)
        assertEquals(AdaptyResult.Success(AdaptyInstallationStatusNotDetermined), adaptyImpl.getCurrentInstallationStatus())

        fakeAdaptyPlugin.simulateRawResponse(AdaptyFakeTestData.GET_CURRENT_INSTALLATION_STATUS_RESPONSE_NOT_AVAILABLE)
        assertEquals(AdaptyResult.Success(AdaptyInstallationStatusNotAvailable), adaptyImpl.getCurrentInstallationStatus())
    }

    @Test
    fun `getFlow method - sends defaults and decodes native flow sample`() = runTest {
        fakeAdaptyPlugin.simulateRawResponse(AdaptyFakeTestData.GET_FLOW_RESPONSE)

        val result = adaptyImpl.getFlow(placementId = "test_placement")

        assertEquals(
            buildJsonObject {
                put("placement_id", "test_placement")
                put("load_timeout", 5.0)
                putJsonObject("fetch_policy") { put("type", "reload_revalidating_cache_data") }
            },
            fakeAdaptyPlugin.capturedRequestJson
        )
        assertIs<AdaptyResult.Success<AdaptyFlow>>(result)
        val flow = result.value
        assertEquals("flow_test_placement", flow.instanceIdentity)
        assertEquals("test_placement", flow.name)
        assertEquals("test_placement", flow.placement.id)
        assertEquals("all_users", flow.placement.audienceName)
        assertEquals("v1", flow.placement.placementAudienceVersionId)
        assertEquals("variation_123", flow.variationId)
        assertEquals("Variation A", flow.variationName)
        assertEquals(1704067200000, flow.responseCreatedAt)
        assertTrue(flow.hasViewConfiguration)
        val paywall = flow.paywalls.single()
        assertEquals("paywall_test_placement", paywall.instanceIdentity)
        assertEquals("com.example.product", paywall.products.single().vendorId)
        assertEquals("adapty_product", paywall.productIdentifiers.single().adaptyProductId)
    }

    @Test
    fun `getPaywallProducts method - decodes native product samples`() = runTest {
        fakeAdaptyPlugin.simulateRawResponse(AdaptyFakeTestData.GET_PAYWALL_PRODUCTS_RESPONSE)
        val result = adaptyImpl.getPaywallProducts(flow = AdaptyFakeTestData.getFlow())
        assertIs<AdaptyResult.Success<List<AdaptyPaywallProduct>>>(result)
        val product = result.value.single()
        assertEquals("com.example.monthly", product.vendorProductId)
        assertEquals("monthly_id", product.adaptyProductId)
        assertEquals("premium", product.accessLevelId)
        assertEquals("subscription", product.productType)
        assertEquals(0, product.paywallProductIndex)
        assertEquals("test_variation_123", product.paywallVariationId)
        assertEquals("test_ab", product.paywallABTestName)
        assertEquals("Test Flow", product.paywallName)
        assertEquals("Premium Monthly", product.localizedTitle)
        assertEquals(AdaptyPrice(amount = 9.99, currencyCode = "USD", currencySymbol = "$", localizedString = "$9.99"), product.price)
        assertNull(product.subscription)

        fakeAdaptyPlugin.simulateRawResponse(AdaptyFakeTestData.GET_PAYWALL_PRODUCTS_RESPONSE_ANDROID)
        val androidResult = adaptyImpl.getPaywallProducts(flow = AdaptyFakeTestData.getFlow())
        assertIs<AdaptyResult.Success<List<AdaptyPaywallProduct>>>(androidResult)
        val androidProduct = androidResult.value.single()
        assertNull(androidProduct.price.currencySymbol)
        assertEquals("yearly-base", androidProduct.subscription?.basePlanId)
        assertEquals(AdaptyRenewalType.AUTORENEWABLE, androidProduct.subscription?.renewalType)
        assertEquals(AdaptySubscriptionPeriod(unit = AdaptyPeriodUnit.YEAR, numberOfUnits = 1), androidProduct.subscription?.period)
    }

    @Test
    fun `getProfile method - decodes native profile samples`() = runTest {
        fakeAdaptyPlugin.simulateRawResponse(AdaptyFakeTestData.GET_PROFILE_RESPONSE_WITH_CUSTOM_ATTRS)
        val withAttributes = adaptyImpl.getProfile()
        assertIs<AdaptyResult.Success<AdaptyProfile>>(withAttributes)
        assertEquals("profile_123", withAttributes.value.profileId)
        assertEquals("user_123", withAttributes.value.customerUserId)
        assertEquals(mapOf("user_level" to 42, "referral_code" to "FRIEND2024"), withAttributes.value.customAttributes)
        assertEquals(
            listOf("apple_search_ads"),
            withAttributes.value.appliedExternalAttributionProviders.map { it.value }
        )
        assertTrue(withAttributes.value.accessLevels.isEmpty())
        assertTrue(withAttributes.value.virtualCurrencies.isEmpty())
    }

    @Test
    fun `identify method - sends customer identity parameters`() = runTest {
        fakeAdaptyPlugin.simulateSuccessResponse()

        adaptyImpl.identify(customerUserId = "user_12345", iosAppAccountToken = AdaptyFakeTestData.IOS_APP_ACCOUNT_TOKEN)
        assertEquals(
            buildJsonObject {
                put("customer_user_id", "user_12345")
                putJsonObject("parameters") { put("app_account_token", AdaptyFakeTestData.IOS_APP_ACCOUNT_TOKEN) }
            },
            fakeAdaptyPlugin.capturedRequestJson
        )

        adaptyImpl.identify(customerUserId = "user_12345", androidObfuscatedAccountId = "android_account_xyz")
        assertEquals(
            buildJsonObject {
                put("customer_user_id", "user_12345")
                putJsonObject("parameters") { put("obfuscated_account_id", "android_account_xyz") }
            },
            fakeAdaptyPlugin.capturedRequestJson
        )
    }

    @Test
    fun `makePromotedPurchase request - forwards payload data`() {
        val request = AdaptyMakePromotedPurchaseRequest(
            product = AdaptyFakeTestData.getPromotedProduct()
                .copy(payloadData = "examplePayloadData")
                .asAdaptyPromotedProductRequest()
        )

        val productJson = jsonInstance.encodeToJsonElement(AdaptyMakePromotedPurchaseRequest.serializer(), request)
            .jsonObject.getValue("product").jsonObject
        assertEquals(JsonPrimitive("examplePayloadData"), productJson["payload_data"])
    }

    @Test
    fun `restorePurchases method - decodes native sample`() = runTest {
        fakeAdaptyPlugin.simulateRawResponse(AdaptyFakeTestData.RESTORE_PURCHASES_RESPONSE_WITH_PREMIUM)

        val result = adaptyImpl.restorePurchases()

        assertIs<AdaptyResult.Success<AdaptyProfile>>(result)
        assertEquals("restored_profile_123", result.value.profileId)
        assertNull(result.value.customerUserId)
        val premium = result.value.accessLevels.getValue("premium")
        assertTrue(premium.isActive)
        assertNull(premium.renewedAt)
        assertNull(premium.expiresAt)
    }

    @Test
    fun `updateCollectingRefundDataConsent method - verify request and response`() = runTest {
        if (isAndroidPlatform) return@runTest
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.updateCollectingRefundDataConsent(consent = true) },
            method = AdaptyPluginMethod.UPDATE_COLLECTING_REFUND_DATA_CONSENT,
            param = AdaptyIosUpdateCollectingRefundDataRequest(consent = true),
            expectedSuccessData = true
        )
    }

    @Test
    fun `updateRefundPreference method - verify request and response`() = runTest {
        if (isAndroidPlatform) return@runTest
        fakeAdaptyPlugin.verifyApiCallResultBehavior(
            apiCall = { adaptyImpl.updateRefundPreference(preference = AdaptyRefundPreference.GRANT) },
            method = AdaptyPluginMethod.UPDATE_REFUND_PREFERENCE,
            param = AdaptyIosUpdateRefundPreferenceRequest(refundPreference = "grant"),
            expectedSuccessData = true
        )
    }

    @Test
    fun `updateRefundPreference method - sends grant_prorated and unknown values as they are`() = runTest {
        if (isAndroidPlatform) return@runTest
        fakeAdaptyPlugin.simulateSuccessResponseForMethod(AdaptyPluginMethod.UPDATE_REFUND_PREFERENCE, true)

        adaptyImpl.updateRefundPreference(preference = AdaptyRefundPreference.GRANT_PRORATED)
        assertEquals(JsonPrimitive("grant_prorated"), fakeAdaptyPlugin.capturedRequestJson["refund_preference"])

        adaptyImpl.updateRefundPreference(preference = AdaptyRefundPreference(AdaptyFakeTestData.UNKNOWN_REFUND_PREFERENCE))
        assertEquals(
            JsonPrimitive(AdaptyFakeTestData.UNKNOWN_REFUND_PREFERENCE),
            fakeAdaptyPlugin.capturedRequestJson["refund_preference"]
        )
    }

    @Suppress("DEPRECATION")
    @Test
    fun `updateRefundPreference method - deprecated iOS enum sends the matching value`() = runTest {
        if (isAndroidPlatform) return@runTest
        fakeAdaptyPlugin.simulateSuccessResponseForMethod(AdaptyPluginMethod.UPDATE_REFUND_PREFERENCE, true)

        AdaptyIosRefundPreference.entries.forEach { preference ->
            adaptyImpl.updateRefundPreference(preference = preference)
            assertEquals(
                JsonPrimitive(preference.name.lowercase()),
                fakeAdaptyPlugin.capturedRequestJson["refund_preference"]
            )
        }
    }
}
