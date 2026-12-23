package com.adapty.kmp.models

/**
 * The developer’s preference for how Apple should handle a user's refund requests (iOS only).
 *
 * Use it with [com.adapty.kmp.Adapty.updateRefundPreference]; it is also reported in
 * [AdaptyRefundSaverSettings.refundPreference]. The predefined values are the ones known when this
 * SDK version was released. Any other identifier is kept as it is, so a value added by the backend
 * later round-trips without an SDK update.
 *
 * @property value the preference identifier as sent over the wire.
 */
public class AdaptyRefundPreference(public val value: String) {

    public companion object {
        /** No specific preference. The system decides how to handle refund requests. */
        public val NO_PREFERENCE: AdaptyRefundPreference = AdaptyRefundPreference("no_preference")

        /** Suggests that refund requests should generally be **granted**. */
        public val GRANT: AdaptyRefundPreference = AdaptyRefundPreference("grant")

        /** Suggests that refund requests should generally be **declined**. */
        public val DECLINE: AdaptyRefundPreference = AdaptyRefundPreference("decline")

        /**
         * Suggests that refund requests should be **granted prorated**.
         *
         * The server stores it, but reports it back as [GRANT].
         */
        public val GRANT_PRORATED: AdaptyRefundPreference = AdaptyRefundPreference("grant_prorated")
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is AdaptyRefundPreference && other.value == value)

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = "AdaptyRefundPreference($value)"
}
