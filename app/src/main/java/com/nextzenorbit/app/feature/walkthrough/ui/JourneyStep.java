package com.nextzenorbit.app.feature.walkthrough.ui;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Interpolator;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentWalkthroughJourneyStepBinding;
import com.nextzenorbit.app.feature.walkthrough.model.JourneyStepItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Single step row inside {@link CandidateJourneyTimeline} with numbered circular badge,
 * optional downward connecting line, title, and description.
 */
public class JourneyStep extends FrameLayout {

    private static final long STEP_ENTRANCE_MS = 220L;
    private static final long CONNECTOR_DRAW_MS = 180L;

    private final ComponentWalkthroughJourneyStepBinding binding;
    private final float slideOffsetPx;
    private boolean hasConnector = true;
    @Nullable
    private AnimatorSet activeAnimator;

    public JourneyStep(@NonNull Context context) {
        this(context, null);
    }

    public JourneyStep(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public JourneyStep(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = ComponentWalkthroughJourneyStepBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
        slideOffsetPx = getResources().getDimension(R.dimen.splash_reveal_translation_y);
    }

    /**
     * Populates step content and hides the connecting line on the final step.
     */
    public void bind(@NonNull JourneyStepItem item, boolean isLastStep) {
        binding.tvStepNumber.setText(item.getNumberRes());
        binding.tvStepTitle.setText(item.getTitleRes());
        binding.tvStepDescription.setText(item.getDescriptionRes());

        hasConnector = !isLastStep;
        binding.viewStepConnector.setVisibility(hasConnector ? View.VISIBLE : View.GONE);
        if (isLastStep) {
            binding.llStepText.setPaddingRelative(
                    binding.llStepText.getPaddingStart(),
                    binding.llStepText.getPaddingTop(),
                    binding.llStepText.getPaddingEnd(),
                    0
            );
        }
    }

    /**
     * Resets this step to its pre-entrance state before staggered reveal.
     */
    public void prepareForEntrance() {
        cancelAnimation();
        setAlpha(0f);
        setTranslationY(slideOffsetPx);
        if (hasConnector) {
            binding.viewStepConnector.setPivotY(0f);
            binding.viewStepConnector.setScaleY(0f);
        }
    }

    /**
     * Animates this step and its downward connecting line into view.
     */
    public void animateEntrance(long startDelayMs, boolean animate) {
        cancelAnimation();
        if (!animate) {
            restoreFinalState();
            return;
        }

        Interpolator decelerate = UiUtils.DECELERATE_INTERPOLATOR;
        List<Animator> animators = new ArrayList<>();

        ObjectAnimator fadeAnim = ObjectAnimator.ofFloat(this, View.ALPHA, 0f, 1f);
        fadeAnim.setStartDelay(startDelayMs);
        fadeAnim.setDuration(STEP_ENTRANCE_MS);
        fadeAnim.setInterpolator(decelerate);
        animators.add(fadeAnim);

        ObjectAnimator slideAnim = ObjectAnimator.ofFloat(this, View.TRANSLATION_Y, slideOffsetPx, 0f);
        slideAnim.setStartDelay(startDelayMs);
        slideAnim.setDuration(STEP_ENTRANCE_MS);
        slideAnim.setInterpolator(decelerate);
        animators.add(slideAnim);

        if (hasConnector) {
            binding.viewStepConnector.setPivotY(0f);
            ObjectAnimator connectorAnim = ObjectAnimator.ofFloat(
                    binding.viewStepConnector, View.SCALE_Y, 0f, 1f);
            connectorAnim.setStartDelay(startDelayMs + 50L);
            connectorAnim.setDuration(CONNECTOR_DRAW_MS);
            connectorAnim.setInterpolator(decelerate);
            animators.add(connectorAnim);
        }

        AnimatorSet set = new AnimatorSet();
        set.playTogether(animators);
        activeAnimator = set;
        set.start();
    }

    private void restoreFinalState() {
        cancelAnimation();
        setAlpha(1f);
        setTranslationY(0f);
        if (hasConnector) {
            binding.viewStepConnector.setScaleY(1f);
        }
    }

    private void cancelAnimation() {
        if (activeAnimator != null) {
            activeAnimator.cancel();
            activeAnimator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimation();
        super.onDetachedFromWindow();
    }
}
