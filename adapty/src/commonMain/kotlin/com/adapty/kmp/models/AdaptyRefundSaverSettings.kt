package com.adapty.kmp.models

/**
 * The profile's Refund Saver settings stored on the Adapty server (iOS only).
 *
 * Returned by [com.adapty.kmp.Adapty.getServerRefundSaverSettings].
 *
 * @property collectingRefundDataConsent The user's consent for collecting refund data, or `null`
 * if it was never set for this profile.
 * @property appDefaultCollectingRefundDataConsent The app's default consent, used when
 * [collectingRefundDataConsent] is `null`.
 * @property refundPreference The refund preference for this profile.
 */
public data class AdaptyRefundSaverSettings internal constructor(
    public val collectingRefundDataConsent: Boolean?,
    public val appDefaultCollectingRefundDataConsent: Boolean,
    public val refundPreference: AdaptyRefundPreference,
)
