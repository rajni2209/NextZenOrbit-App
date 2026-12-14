package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.LayoutWalkthroughAiPlatformBinding;

/**
 * Second walkthrough screen ("AI Platform") presenting the Candidate Journey Timeline,
 * Orbit Modules dashboard with 91% automation coverage animation, and capability indicators.
 */
public class AIPlatformScreen extends FrameLayout implements WalkthroughPageScreen {

    private static final long INTRO_FADE_MS = 220L;

    private final LayoutWalkthroughAiPlatformBinding binding;
    @Nullable
    private View.OnLayoutChangeListener headingLayoutListener;

    public AIPlatformScreen(@NonNull Context context) {
        this(context, null);
    }

    public AIPlatformScreen(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AIPlatformScreen(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = LayoutWalkthroughAiPlatformBinding.inflate(
                android.view.LayoutInflater.from(context),
                this,
                true
        );
        headingLayoutListener = GradientTextHelper.applyHighlightGradient(
                binding.tvAiHeading,
                R.string.walkthrough_ai_heading,
                R.string.walkthrough_ai_heading_highlight
        );
        prepareEntranceState();
    }

    /**
     * Resets animated sections so entrance animations replay cleanly whenever the screen is visited.
     */
    public void prepareEntranceState() {
        if (!UiUtils.areAnimationsEnabled(getContext())) {
            binding.tvAiHeading.setAlpha(1f);
            binding.tvAiDescription.setAlpha(1f);
            binding.candidateJourneyTimeline.playEntranceAnimation(false);
            binding.orbitModulesCard.animateCoverageProgress(false);
            return;
        }
        binding.tvAiHeading.animate().cancel();
        binding.tvAiDescription.animate().cancel();
        binding.tvAiHeading.setAlpha(0f);
        binding.tvAiDescription.setAlpha(0f);
        binding.candidateJourneyTimeline.prepareForEntrance();
        binding.orbitModulesCard.resetCoverageProgress();
    }

    /**
     * Plays heading fade-in, sequential 01–04 timeline reveal, and 0% to 91% progress animation
     * when the AI Platform screen becomes active.
     */
    @Override
    public void onScreenBecameActive() {
        boolean animate = UiUtils.areAnimationsEnabled(getContext());
        if (!animate) {
            binding.tvAiHeading.setAlpha(1f);
            binding.tvAiDescription.setAlpha(1f);
            binding.candidateJourneyTimeline.playEntranceAnimation(false);
            binding.orbitModulesCard.animateCoverageProgress(false);
            return;
        }

        binding.tvAiHeading.animate()
                .alpha(1f)
                .setDuration(INTRO_FADE_MS)
                .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                .start();
        binding.tvAiDescription.animate()
                .alpha(1f)
                .setStartDelay(40L)
                .setDuration(INTRO_FADE_MS)
                .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                .start();

        binding.candidateJourneyTimeline.playEntranceAnimation(true);
        binding.orbitModulesCard.animateCoverageProgress(true);
    }

    @Override
    public void cancelPageAnimations() {
        binding.tvAiHeading.animate().cancel();
        binding.tvAiDescription.animate().cancel();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelPageAnimations();
        if (headingLayoutListener != null) {
            binding.tvAiHeading.removeOnLayoutChangeListener(headingLayoutListener);
            headingLayoutListener = null;
        }
        super.onDetachedFromWindow();
    }
}
