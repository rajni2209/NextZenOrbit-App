package com.nextzenorbit.app.feature.legal.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

/**
 * Descriptor for the reusable bottom contact card rendered on each legal policy screen.
 */
public final class PolicyContactInfo {

    @DrawableRes
    private final int iconRes;
    @StringRes
    private final int titleRes;
    @StringRes
    private final int descriptionRes;
    @StringRes
    private final int emailRes;

    public PolicyContactInfo(
            @DrawableRes int iconRes,
            @StringRes int titleRes,
            @StringRes int descriptionRes,
            @StringRes int emailRes
    ) {
        this.iconRes = iconRes;
        this.titleRes = titleRes;
        this.descriptionRes = descriptionRes;
        this.emailRes = emailRes;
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

    @StringRes
    public int getEmailRes() {
        return emailRes;
    }
}
