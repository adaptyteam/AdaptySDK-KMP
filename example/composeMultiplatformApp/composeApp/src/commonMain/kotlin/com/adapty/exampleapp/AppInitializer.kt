package com.adapty.exampleapp

import KMPAdapty.example.composeApp.BuildConfig
import com.adapty.kmp.Adapty
import com.adapty.kmp.models.AdaptyConfig
import com.adapty.kmp.models.AdaptyLogLevel
import com.adapty.kmp.models.AdaptyResult
import com.adapty.kmp.models.onError
import com.adapty.kmp.models.onSuccess
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

data class ActivationOptions(
    val observerMode: Boolean = false,
    val activateUI: Boolean = true,
    val adaptyAttributionEnabled: Boolean = false,
    val adIdCollectionDisabled: Boolean = false,
    val serverCluster: AdaptyConfig.ServerCluster? = null,
    val customerUserId: String? = null,
    val logLevel: AdaptyLogLevel = AdaptyLogLevel.DEBUG,
)

object AppInitializer {

    fun initialize() {
        AppLogger.initialize()
        Adapty.setOnProfileUpdatedListener { AppLogger.d("[early] Profile updated: ${it.profileId}") }
        if (Constants.E2E_DEFER_ACTIVATION) return
        MainScope().launch {
            activate(ActivationOptions())
        }
    }

    suspend fun activate(options: ActivationOptions): AdaptyResult<Unit> {
        val adaptyKey:String = BuildConfig.ADAPTY_API_KEY?: "ADAPTY_API_KEY_HERE"
        AppLogger.d("Adapty activation with $options")
        return Adapty.activate(
            AdaptyConfig.Builder(adaptyKey)
                .withLogLevel(options.logLevel)
                .withObserverMode(options.observerMode) //default false
                .withCustomerUserId(options.customerUserId)
                .withIpAddressCollectionDisabled(false) //default false
                .withAdaptyAttributionEnabled(options.adaptyAttributionEnabled) //default false
                .withAppleIdfaCollectionDisabled(options.adIdCollectionDisabled)
                .withGoogleAdvertisingIdCollectionDisabled(options.adIdCollectionDisabled) // default false
                .withActivateUI(options.activateUI)
                .apply { options.serverCluster?.let { withServerCluster(it) } }
                .build()
        )
            .onSuccess {
                AppLogger.d("Adapty activation success")
            }
            .onError { error ->
                AppLogger.e("Adapty activation failed", error)
            }
    }
}
