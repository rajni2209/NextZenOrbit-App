package com.nextzenorbit.app.feature.dashboard.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

/**
 * Immutable UI model describing a single entry in the dashboard navigation drawer.
 */
public final class DashboardDrawerItem {

    /**
     * Optional pill badge displayed beside a drawer item title.
     */
    public enum BadgeType {
        NONE,
        AI,
        NEW
    }

    private final int id;
    @StringRes
    private final int titleRes;
    @DrawableRes
    private final int iconRes;
    private final BadgeType badgeType;

    public DashboardDrawerItem(
            int id,
            @StringRes int titleRes,
            @DrawableRes int iconRes,
            BadgeType badgeType
    ) {
        this.id = id;
        this.titleRes = titleRes;
        this.iconRes = iconRes;
        this.badgeType = badgeType;
    }

    public int getId() {
        return id;
    }

    @StringRes
    public int getTitleRes() {
        return titleRes;
    }

    @DrawableRes
    public int getIconRes() {
        return iconRes;
    }

    public BadgeType getBadgeType() {
        return badgeType;
    }
}
