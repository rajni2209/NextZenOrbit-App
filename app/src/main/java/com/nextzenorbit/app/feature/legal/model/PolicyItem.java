package com.nextzenorbit.app.feature.legal.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

/**
 * Immutable descriptor for a clickable legal policy card and its corresponding detail header.
 */
public final class PolicyItem {

    @NonNull
    private final PolicyType type;
    @DrawableRes
    private final int iconRes;
    @StringRes
    private final int titleRes;
    @StringRes
    private final int detailTitleRes;
    @StringRes
    private final int descriptionRes;
    @StringRes
    private final int lastUpdatedRes;

    public PolicyItem(
            @NonNull PolicyType type,
            @DrawableRes int iconRes,
            @StringRes int titleRes,
            @StringRes int detailTitleRes,
            @StringRes int descriptionRes,
            @StringRes int lastUpdatedRes
    ) {
        this.type = type;
        this.iconRes = iconRes;
        this.titleRes = titleRes;
        this.detailTitleRes = detailTitleRes;
        this.descriptionRes = descriptionRes;
        this.lastUpdatedRes = lastUpdatedRes;
    }

    @NonNull
    public PolicyType getType() {
        return type;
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
    public int getDetailTitleRes() {
        return detailTitleRes;
    }

    @StringRes
    public int getDescriptionRes() {
        return descriptionRes;
    }

    @StringRes
    public int getLastUpdatedRes() {
        return lastUpdatedRes;
    }
}
