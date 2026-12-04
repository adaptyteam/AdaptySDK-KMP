package com.adapty.kmp.models

/**
 * Enumerates all possible error codes returned by the Adapty SDK.
 *
 * Each [AdaptyError] includes a corresponding [AdaptyErrorCode] that helps identify
 * the source or type of failure, such as network issues, StoreKit problems,
 * or internal SDK errors.
 *
 * These values may come from:
 * - System StoreKit errors (for iOS and macOS)
 * - Platform or SDK-level issues
 * - Adapty backend errors
 *
 * You can use this to implement more granular error handling and user feedback.
 *
 * Example:
 * ```
 * when (error.code) {
 *     AdaptyErrorCode.PAYMENT_CANCELLED -> showMessage("Purchase cancelled.")
 *     AdaptyErrorCode.ITEM_UNAVAILABLE -> showMessage("This item is not available.")
 *     else -> logError(error)
 * }
 * ```
 *
 * @property value The raw integer value of the error, corresponding to platform or backend codes.
 *
 * @see AdaptyError
 */
public enum class AdaptyErrorCode(internal val value: Int) {

    //////////////////////////////
    /// System StoreKit codes. ///
    //////////////////////////////
    UNKNOWN(0),
    CLIENT_INVALID(1),
    PAYMENT_CANCELLED(2),
    PAYMENT_INVALID(3),
    PAYMENT_NOT_ALLOWED(4),
    ITEM_UNAVAILABLE(5),
    CLOUD_SERVICE_PERMISSION_DENIED(6),
    CLOUD_SERVICE_NETWORK_CONNECTION_FAILED(7),
    CLOUD_SERVICE_REVOKED(8),
    PRIVACY_ACKNOWLEDGEMENT_REQUIRED(9),
    UNAUTHORIZED_REQUEST_DATA(10),
    INVALID_OFFER_IDENTIFIER(11),
    INVALID_SIGNATURE(12),
    MISSING_OFFER_PARAMS(13),
    INVALID_OFFER_PRICE(14),

    /////////////////////////////
    /// Custom Android codes. ///
    /////////////////////////////
    ADAPTY_NOT_INITIALIZED(20),
    PRODUCT_NOT_FOUND(22),
    INVALID_JSON(23),
    CURRENT_SUBSCRIPTION_TO_UPDATE_NOT_FOUND_IN_HISTORY(24),
    PENDING_PURCHASE(25),
    BILLING_SERVICE_TIMEOUT(97),
    FEATURE_NOT_SUPPORTED(98),
    BILLING_SERVICE_DISCONNECTED(99),
    BILLING_SERVICE_UNAVAILABLE(102),
    BILLING_UNAVAILABLE(103),
    DEVELOPER_ERROR(105),
    BILLING_ERROR(106),
    ITEM_ALREADY_OWNED(107),
    ITEM_NOT_OWNED(108),
    BILLING_NETWORK_ERROR(112),

    //////////////////////////////
    /// Custom StoreKit codes. ///
    //////////////////////////////
    NO_PRODUCT_IDS_FOUND(1000),
    PRODUCT_REQUEST_FAILED(1002),
    CANT_MAKE_PAYMENTS(1003),
    NO_PURCHASES_TO_RESTORE(1004),
    CANT_READ_RECEIPT(1005),
    PRODUCT_PURCHASE_FAILED(1006),
    REFRESH_RECEIPT_FAILED(1010),
    RECEIVE_RESTORED_TRANSACTIONS_FAILED(1011),
    FETCH_SUBSCRIPTION_STATUS_FAILED(1020),
    UNKNOWN_TRANSACTION_ID(1030),

    /** The payment is deferred, e.g. awaiting Ask to Buy approval. */
    PAYMENT_PENDING_ERROR(1050),

    /**
     * The billing plan selected for the purchase (the product's
     * [AdaptySubscriptionPricingTerms.billingPlan]) is not available. iOS 26.4+ only
     * (App Store commitment subscriptions); never returned on Android or on iOS below 26.4,
     * where products are bought up front.
     */
    BILLING_PLAN_UNAVAILABLE(1060),

    /////////////////////////////
    /// Custom network codes. ///
    /////////////////////////////

    AUTHENTICATION_ERROR(2002), // You need to be authenticated to perform requests.
    BAD_REQUEST(2003),
    SERVER_ERROR(2004), // Response code is 429 or 500s.
    NETWORK_FAILED(2005), // Network request failed
    DECODING_FAILED(2006),
    ENCODING_FAILED(2009),
    ANALYTICS_DISABLED(3000),
    WRONG_PARAMETER(3001),
    ACTIVATE_ONCE_ERROR(3005),
    PROFILE_WAS_CHANGED(3006),
    UNSUPPORTED_DATA(3007),

    /** `logout` was called for a user that was never identified. */
    UNIDENTIFIED_USER_LOGOUT(3020),
    FETCH_TIMEOUT_ERROR(3101),

    /** iOS: another operation of the same kind is running, e.g. a store message show. */
    OPERATION_IN_PROGRESS(3201),

    /** iOS: a required system resource could not be resolved, e.g. no foreground window scene to show store messages in. */
    RESOLVER_FAILURE(3202),

    ////////////////////////
    /// Custom UI codes. ///
    ////////////////////////

    /** The flow can't be shown here. On iOS, the device's iOS is below 16, which flows require. */
    PLATFORM_NOT_SUPPORTED(4001),

    /** iOS: an onboarding was requested while AdaptyUI was not activated. */
    ADAPTY_NOT_ACTIVATED(4002),

    /** iOS: a flow view was requested while AdaptyUI was not activated. */
    ADAPTY_UI_NOT_ACTIVATED(4003),

    /** iOS: AdaptyUI was activated more than once. */
    ADAPTY_UI_ACTIVATE_ONCE(4005),

    /** iOS: the flow has an element of an unexpected type. */
    WRONG_COMPONENT_TYPE(4103),

    /** The flow has an asset of an unexpected type. */
    WRONG_ASSET_TYPE(4104),

    /** The flow script threw an exception. */
    JS_EXCEPTION(4105),

    /** The flow script went to a navigator the flow doesn't have. */
    NAVIGATOR_NOT_FOUND(4106),

    /** An open-URL action of the flow has no valid URL. */
    INVALID_ACTION_URL(4107),

    /** iOS: an open-URL action asked for the in-app browser with a URL only the external browser can open, such as `mailto:`. */
    UNSUPPORTED_URL_SCHEME(4108),

    /** iOS: the web view of an onboarding failed. */
    WEB_KIT(4200),

    /** The native platform view of a flow failed to initialize. */
    PLATFORM_VIEW(4300),

    OPERATION_INTERRUPTED(9000),

    /////////////////////////////
    /////// Plugin codes. ///////
    /////////////////////////////

    EMPTY_RESULT(10001),
    INTERNAL_PLUGIN_ERROR(10002);
}
