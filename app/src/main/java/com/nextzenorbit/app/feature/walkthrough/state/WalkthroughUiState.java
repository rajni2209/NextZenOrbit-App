package com.nextzenorbit.app.feature.walkthrough.state;

import androidx.annotation.NonNull;

import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughPageConfig;

/**
 * Immutable UI state for the "How It Works" walkthrough flow.
 */
public final class WalkthroughUiState {

    public static final int DIRECTION_NONE = 0;
    public static final int DIRECTION_NEXT = 1;
    public static final int DIRECTION_PREVIOUS = -1;

    private final int currentIndex;
    private final int totalPages;
    private final int transitionDirection;
    private final WalkthroughPageConfig currentPage;

    public WalkthroughUiState(
            int currentIndex,
            int totalPages,
            int transitionDirection,
            @NonNull WalkthroughPageConfig currentPage
    ) {
        this.currentIndex = currentIndex;
        this.totalPages = totalPages;
        this.transitionDirection = transitionDirection;
        this.currentPage = currentPage;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public int getTransitionDirection() {
        return transitionDirection;
    }

    @NonNull
    public WalkthroughPageConfig getCurrentPage() {
        return currentPage;
    }

    public boolean canGoPrevious() {
        return currentIndex > 0;
    }

    public boolean canGoNext() {
        return currentIndex + 1 < totalPages;
    }
}
