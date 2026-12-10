package com.adapty.kmp.internal

import com.adapty.kmp.models.AdaptyUICustomLocalizationResolver

/**
 * Custom localization resolvers of the flow views being created, by the `custom_id` sent to
 * native. Native asks one with `flow_view_did_ask_localization` and the SDK answers with
 * `flow_view_did_answer_localization`.
 *
 * Not thread-safe: use it on the main thread only, where the ask event is handled.
 */
@AdaptyKMPInternal
public object AdaptyUILocalizationResolvers {
    private var next = 0
    private val resolvers = mutableMapOf<String, AdaptyUICustomLocalizationResolver>()

    public fun register(resolver: AdaptyUICustomLocalizationResolver): String {
        val id = "kmp_${next++}"
        resolvers[id] = resolver
        return id
    }

    public fun unregister(id: String) {
        resolvers.remove(id)
    }

    internal fun resolverFor(id: String): AdaptyUICustomLocalizationResolver? = resolvers[id]
}
