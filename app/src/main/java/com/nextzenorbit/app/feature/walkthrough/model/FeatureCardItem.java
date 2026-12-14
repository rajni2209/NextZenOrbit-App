package com.nextzenorbit.app.feature.walkthrough.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

/**
 * Immutable UI descriptor for a single informational feature card in the walkthrough grid.
 */
public final class FeatureCardItem {

    @DrawableRes
    private final int iconRes;
    @StringRes
    private final int titleRes;
    @StringRes
    private final int descriptionRes;

    public FeatureCardItem(
            @DrawableRes int iconRes,
            @StringRes int titleRes,
            @StringRes int descriptionRes
    ) {
        this.iconRes = iconRes;
        this.titleRes = titleRes;
        this.descriptionRes = descriptionRes;
    }

    @DrawableRes
    public int getIconRes() {
        return iconRes;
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
