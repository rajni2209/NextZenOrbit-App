package com.nextzenorbit.app.feature.walkthrough.model;

import androidx.annotation.StringRes;

/**
 * Immutable descriptor for a single step in the Candidate Journey timeline.
 */
public final class JourneyStepItem {

    @StringRes
    private final int numberRes;
    @StringRes
    private final int titleRes;
    @StringRes
    private final int descriptionRes;

    public JourneyStepItem(
            @StringRes int numberRes,
            @StringRes int titleRes,
            @StringRes int descriptionRes
    ) {
        this.numberRes = numberRes;
        this.titleRes = titleRes;
        this.descriptionRes = descriptionRes;
    }

    @StringRes
    public int getNumberRes() {
        return numberRes;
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
