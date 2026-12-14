package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.res.ColorStateList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentWalkthroughFooterBinding;
import com.nextzenorbit.app.feature.walkthrough.state.WalkthroughUiState;

/**
 * Reusable controller for the fixed walkthrough bottom bar housing Previous,
 * {@link AnimatedPagination}, and Next/Apply action controls.
 */
public final class WalkthroughFooter {

    private static final float DISABLED_ALPHA = 0.42f;
    private static final float ENABLED_ALPHA = 1.0f;
    private static final float NEXT_PRESS_SCALE = 0.96f;

    private final ComponentWalkthroughFooterBinding binding;
    @Nullable
    private final Runnable onApplyClicked;
    private int lastPageCount = -1;
    private int lastPageIndex = -1;
    private boolean isLastPage = false;

    public WalkthroughFooter(
            @NonNull ComponentWalkthroughFooterBinding binding,
            @NonNull Runnable onPreviousClicked,
            @NonNull Runnable onNextClicked,
            @Nullable Runnable onApplyClicked
    ) {
        this.binding = binding;
        this.onApplyClicked = onApplyClicked;
        binding.btnWalkthroughPrevious.setOnClickListener(v -> onPreviousClicked.run());
        UiUtils.attachPressScaleFeedback(binding.btnWalkthroughNext, NEXT_PRESS_SCALE);
        binding.btnWalkthroughNext.setOnClickListener(v -> {
            if (isLastPage) {
                if (this.onApplyClicked != null) {
                    this.onApplyClicked.run();
                }
            } else {
                onNextClicked.run();
            }
        });
    }

    /**
     * Synchronizes Previous, Next/Apply action state, and animated pagination dots with
     * {@link WalkthroughUiState}.
     */
    public void render(@NonNull WalkthroughUiState state) {
        boolean canGoPrevious = state.canGoPrevious();
        binding.btnWalkthroughPrevious.setEnabled(canGoPrevious);
        binding.btnWalkthroughPrevious.setAlpha(canGoPrevious ? ENABLED_ALPHA : DISABLED_ALPHA);
        int prevTintColor = ContextCompat.getColor(
                binding.getRoot().getContext(),
                canGoPrevious ? R.color.home_text_primary : R.color.home_text_secondary
        );
        binding.btnWalkthroughPrevious.setTextColor(prevTintColor);
        binding.btnWalkthroughPrevious.setIconTint(ColorStateList.valueOf(prevTintColor));

        boolean canGoNext = state.canGoNext();
        isLastPage = !canGoNext;
        binding.btnWalkthroughNext.setEnabled(true);
        binding.btnWalkthroughNext.setAlpha(ENABLED_ALPHA);
        binding.btnWalkthroughNext.setText(
                canGoNext ? R.string.walkthrough_action_next : R.string.walkthrough_action_apply
        );

        if (lastPageCount != state.getTotalPages()) {
            lastPageCount = state.getTotalPages();
            binding.walkthroughPagination.setPageCount(lastPageCount);
        }

        boolean shouldAnimateDot = lastPageIndex != -1
                && lastPageIndex != state.getCurrentIndex()
                && state.getTransitionDirection() != WalkthroughUiState.DIRECTION_NONE;
        binding.walkthroughPagination.setCurrentPage(state.getCurrentIndex(), shouldAnimateDot);
        lastPageIndex = state.getCurrentIndex();
    }
}
