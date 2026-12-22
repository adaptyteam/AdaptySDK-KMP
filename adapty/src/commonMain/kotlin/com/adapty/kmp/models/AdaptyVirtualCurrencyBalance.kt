package com.adapty.kmp.models

/**
 * The balance of one virtual currency on the profile.
 *
 * @property available The amount of the currency available to the user.
 *
 * @see AdaptyProfile.virtualCurrencies
 */
public data class AdaptyVirtualCurrencyBalance internal constructor(
    public val available: Long,
)
