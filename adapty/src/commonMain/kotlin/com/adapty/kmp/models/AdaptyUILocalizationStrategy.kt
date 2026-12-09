package com.adapty.kmp.models

/**
 * How a flow view matches the user's preferred locales to the localizations of the flow.
 *
 * - [AUTO] (the default): [AdaptyUILocalizationResolver.LEGACY] for paywalls from the legacy
 *   Paywall Builder, [AdaptyUILocalizationResolver.SYSTEM] for all other flows.
 * - [SYSTEM]: tries the preferred locales in order; each one takes the closest localization of the
 *   flow, taking regions, scripts and language synonyms into account. Without a match, the flow's
 *   default localization is shown.
 * - [LEGACY]: the algorithm of SDKs before 4.0: only the first preferred locale is used, with
 *   subtags removed from the right until it matches.
 * - [custom]: chooses the localization in your own code, see [AdaptyUICustomLocalizationResolver].
 */
public class AdaptyUILocalizationStrategy private constructor(
    /** The built-in resolver; for a [custom] strategy, the one that chooses when the custom resolver doesn't. */
    public val resolver: AdaptyUILocalizationResolver,
    /** The custom resolver of a [custom] strategy, `null` for a built-in one. */
    public val customResolver: AdaptyUICustomLocalizationResolver?,
) {

    public companion object {
        public val AUTO: AdaptyUILocalizationStrategy =
            AdaptyUILocalizationStrategy(AdaptyUILocalizationResolver.AUTO, null)
        public val SYSTEM: AdaptyUILocalizationStrategy =
            AdaptyUILocalizationStrategy(AdaptyUILocalizationResolver.SYSTEM, null)
        public val LEGACY: AdaptyUILocalizationStrategy =
            AdaptyUILocalizationStrategy(AdaptyUILocalizationResolver.LEGACY, null)

        /**
         * Chooses the localization with [resolver]. When it returns `null`, an id the flow doesn't
         * have, or throws, [fallbackResolver] chooses.
         */
        public fun custom(
            resolver: AdaptyUICustomLocalizationResolver,
            fallbackResolver: AdaptyUILocalizationResolver = AdaptyUILocalizationResolver.AUTO,
        ): AdaptyUILocalizationStrategy = AdaptyUILocalizationStrategy(fallbackResolver, resolver)
    }

    override fun equals(other: Any?): Boolean =
        other is AdaptyUILocalizationStrategy &&
                other.resolver == resolver &&
                other.customResolver === customResolver

    override fun hashCode(): Int = 31 * resolver.hashCode() + (customResolver?.hashCode() ?: 0)

    override fun toString(): String =
        if (customResolver == null) "AdaptyUILocalizationStrategy.$resolver"
        else "AdaptyUILocalizationStrategy.custom(fallbackResolver: $resolver)"
}

/** The built-in localization resolvers, see [AdaptyUILocalizationStrategy]. */
public enum class AdaptyUILocalizationResolver {
    AUTO,
    SYSTEM,
    LEGACY,
}

/**
 * Chooses the localization of a flow in your own code.
 *
 * It is asked only for a flow with more than one localization, while the view is being created,
 * and it runs on the main thread: keep it quick, the SDK stops waiting after a short timeout and
 * the fallback resolver chooses.
 */
public fun interface AdaptyUICustomLocalizationResolver {
    /**
     * @param preferredLocales The preferred locales passed to the view, in order of preference.
     * @param source The localizations of the flow.
     * @return One of [AdaptyUILocalizationSource.locales] (or its default), spelled exactly as
     * given, or `null` to leave the choice to the fallback resolver.
     */
    public fun resolve(preferredLocales: List<String>, source: AdaptyUILocalizationSource): String?
}

/** The localizations of a flow, given to an [AdaptyUICustomLocalizationResolver]. */
public data class AdaptyUILocalizationSource(
    /** The localization ids the flow has. */
    val locales: List<String>,
    /** The flow's default localization id. */
    val defaultLocale: String? = null,
)
