package com.nextzenorbit.app.feature.legal.model;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

/**
 * Descriptor for an informational highlight card shown at the top of Privacy Policy.
 */
public final class PrivacyFeatureItem {

    @DrawableRes
    private final int iconRes;
    @ColorRes
    private final int accentColorRes;
    @StringRes
    private final int titleRes;
    @StringRes
    private final int descriptionRes;

    public PrivacyFeatureItem(
            @DrawableRes int iconRes,
            @ColorRes int accentColorRes,
            @StringRes int titleRes,
            @StringRes int descriptionRes
    ) {
        this.iconRes = iconRes;
        this.accentColorRes = accentColorRes;
        this.titleRes = titleRes;
        this.descriptionRes = descriptionRes;
    }

    @DrawableRes
    public int getIconRes() {
        return iconRes;
    }

    @ColorRes
    public int getAccentColorRes() {
        return accentColorRes;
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
