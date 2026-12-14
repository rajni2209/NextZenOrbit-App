package com.nextzenorbit.app.feature.walkthrough.model;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

/**
 * Immutable descriptor for an illustrative animated metric card inside {@code AnalyticsDashboard}.
 */
public final class AnalyticsMetricItem {

    @StringRes
    private final int labelRes;
    private final String prefix;
    private final float targetValue;
    private final int decimalPlaces;
    private final String suffix;

    public AnalyticsMetricItem(
            @StringRes int labelRes,
            @NonNull String prefix,
            float targetValue,
            int decimalPlaces,
            @NonNull String suffix
    ) {
        this.labelRes = labelRes;
        this.prefix = prefix;
        this.targetValue = targetValue;
        this.decimalPlaces = decimalPlaces;
        this.suffix = suffix;
    }

    @StringRes
    public int getLabelRes() {
        return labelRes;
    }

    @NonNull
    public String getPrefix() {
        return prefix;
    }

    public float getTargetValue() {
        return targetValue;
    }

    public int getDecimalPlaces() {
        return decimalPlaces;
    }

    @NonNull
    public String getSuffix() {
        return suffix;
    }
}
