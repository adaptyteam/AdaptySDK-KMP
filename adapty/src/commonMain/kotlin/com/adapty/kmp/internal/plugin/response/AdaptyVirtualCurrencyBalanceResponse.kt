package com.adapty.kmp.internal.plugin.response

import com.adapty.kmp.models.AdaptyVirtualCurrencyBalance
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class AdaptyVirtualCurrencyBalanceResponse(
    @SerialName("available")
    val available: Long,
)

internal fun AdaptyVirtualCurrencyBalanceResponse.asAdaptyVirtualCurrencyBalance(): AdaptyVirtualCurrencyBalance =
    AdaptyVirtualCurrencyBalance(available = available)
