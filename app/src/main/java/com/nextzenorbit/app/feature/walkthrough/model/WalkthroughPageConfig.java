package com.nextzenorbit.app.feature.walkthrough.model;

import androidx.annotation.NonNull;

/**
 * Configuration entry representing one screen in the "How It Works" walkthrough sequence.
 */
public final class WalkthroughPageConfig {

    private final String id;
    private final WalkthroughPageType type;

    public WalkthroughPageConfig(
            @NonNull String id,
            @NonNull WalkthroughPageType type
    ) {
        this.id = id;
        this.type = type;
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public WalkthroughPageType getType() {
        return type;
    }
}
