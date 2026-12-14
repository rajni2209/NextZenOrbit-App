package com.nextzenorbit.app.feature.walkthrough.model;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

/**
 * Immutable descriptor for a compact capability indicator chip below Orbit Modules.
 */
public final class CapabilityIndicatorItem {

    @ColorRes
    private final int dotColorRes;
    @StringRes
    private final int labelRes;

    public CapabilityIndicatorItem(@ColorRes int dotColorRes, @StringRes int labelRes) {
        this.dotColorRes = dotColorRes;
        this.labelRes = labelRes;
    }

    @ColorRes
    public int getDotColorRes() {
        return dotColorRes;
    }

    @StringRes
    public int getLabelRes() {
        return labelRes;
    }
}
