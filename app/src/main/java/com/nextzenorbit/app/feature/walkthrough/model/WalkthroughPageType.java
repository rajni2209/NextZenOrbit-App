package com.nextzenorbit.app.feature.walkthrough.model;

/**
 * Enumerates supported walkthrough screen types rendered inside {@code WalkthroughContent}.
 * Additional screens can be registered here and in {@link WalkthroughConfig} without changing
 * header, footer, or pagination logic.
 */
public enum WalkthroughPageType {
    PREMIUM_FEATURES,
    AI_PLATFORM,
    ANALYTICS,
    INTEGRATIONS
}
