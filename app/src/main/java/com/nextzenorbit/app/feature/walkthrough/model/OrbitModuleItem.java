package com.nextzenorbit.app.feature.walkthrough.model;

import androidx.annotation.StringRes;

/**
 * Immutable descriptor for a featured module row inside the Orbit Modules dashboard card.
 */
public final class OrbitModuleItem {

    @StringRes
    private final int titleRes;
    @StringRes
    private final int descriptionRes;

    public OrbitModuleItem(@StringRes int titleRes, @StringRes int descriptionRes) {
        this.titleRes = titleRes;
        this.descriptionRes = descriptionRes;
    }

    @StringRes
    public int getTitleRes() {
        return titleRes;
    }

    @StringRes
    public int getDescriptionRes() {
        return descriptionRes;
    }
}
