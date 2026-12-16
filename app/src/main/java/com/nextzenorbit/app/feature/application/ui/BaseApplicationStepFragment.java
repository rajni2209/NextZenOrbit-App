package com.nextzenorbit.app.feature.application.ui;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;

/**
 * Shared base fragment for candidate application steps providing consistent IME bottom
 * padding adaptation so all fields remain scrollable above the software keyboard.
 */
public abstract class BaseApplicationStepFragment extends Fragment {

    private int baseScrollBottomPadding = -1;
    private int pendingImeBottomPadding = 0;

    @Nullable
    protected abstract NestedScrollView getStepScrollView();

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        NestedScrollView scrollView = getStepScrollView();
        if (scrollView != null) {
            scrollView.setVerticalScrollBarEnabled(false);
            scrollView.setHorizontalScrollBarEnabled(false);
            baseScrollBottomPadding = scrollView.getPaddingBottom();
            if (pendingImeBottomPadding > 0) {
                applyScrollBottomPadding(scrollView);
            }
        }
    }

    /**
     * Resets the step's internal scroll position to the top.
     */
    public final void resetScrollToTop() {
        NestedScrollView scrollView = getStepScrollView();
        if (scrollView != null) {
            scrollView.scrollTo(0, 0);
        }
    }

    /**
     * Adjusts bottom padding on the step's scroll container when the IME is visible.
     */
    public final void setImeBottomPadding(int extraBottomPaddingPx) {
        pendingImeBottomPadding = Math.max(0, extraBottomPaddingPx);
        NestedScrollView scrollView = getStepScrollView();
        if (scrollView != null) {
            applyScrollBottomPadding(scrollView);
        }
    }

    private void applyScrollBottomPadding(@NonNull NestedScrollView scrollView) {
        if (baseScrollBottomPadding < 0) {
            baseScrollBottomPadding = scrollView.getPaddingBottom();
        }
        scrollView.setPaddingRelative(
                scrollView.getPaddingStart(),
                scrollView.getPaddingTop(),
                scrollView.getPaddingEnd(),
                baseScrollBottomPadding + pendingImeBottomPadding
        );
    }

    @Override
    public void onDestroyView() {
        baseScrollBottomPadding = -1;
        super.onDestroyView();
    }
}
