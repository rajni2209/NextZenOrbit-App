package com.nextzenorbit.app.feature.walkthrough.ui;

/**
 * Optional lifecycle contract for walkthrough page views that run entrance animations when active
 * and cancel active animations when navigating away.
 */
interface WalkthroughPageScreen {
    void onScreenBecameActive();

    void cancelPageAnimations();

    default void adaptToViewport(int viewportWidthPx, int viewportHeightPx) {
        // Optional viewport-aware adjustment hook
    }
}
