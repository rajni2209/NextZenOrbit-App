package com.nextzenorbit.app.feature.application.ui;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentApplicationStepperBinding;

/**
 * Coordinates the unified five-node horizontal progress indicator across all five
 * candidate application screens.
 */
public final class ApplicationStepperController {

    public static final int TOTAL_STEPS = 5;
    private static final long STEP_ANIM_DURATION_MS = 230L;

    private final ComponentApplicationStepperBinding binding;
    private final Context context;
    private final int activeLabelColor;
    private final int inactiveLabelColor;
    private final FastOutSlowInInterpolator interpolator = new FastOutSlowInInterpolator();

    private final View[] progressTracks;
    private final View[] nodeHalos;
    private final View[] nodeBgs;
    private final View[] nodeDots;
    private final ImageView[] nodeChecks;
    private final TextView[] stepLabels;
    private final ValueAnimator[] labelColorAnimators = new ValueAnimator[TOTAL_STEPS];

    private int currentStep = -1;

    public ApplicationStepperController(@NonNull ComponentApplicationStepperBinding binding) {
        this.binding = binding;
        this.context = binding.getRoot().getContext();
        this.activeLabelColor = ContextCompat.getColor(context, R.color.brand_secondary);
        this.inactiveLabelColor = ContextCompat.getColor(context, R.color.home_text_secondary);

        this.progressTracks = new View[]{
                binding.viewProgress12,
                binding.viewProgress23,
                binding.viewProgress34,
                binding.viewProgress45
        };
        this.nodeHalos = new View[]{
                binding.viewNode1Halo,
                binding.viewNode2Halo,
                binding.viewNode3Halo,
                binding.viewNode4Halo,
                binding.viewNode5Halo
        };
        this.nodeBgs = new View[]{
                binding.viewNode1Bg,
                binding.viewNode2Bg,
                binding.viewNode3Bg,
                binding.viewNode4Bg,
                binding.viewNode5Bg
        };
        this.nodeDots = new View[]{
                binding.viewNode1Dot,
                binding.viewNode2Dot,
                binding.viewNode3Dot,
                binding.viewNode4Dot,
                binding.viewNode5Dot
        };
        this.nodeChecks = new ImageView[]{
                binding.ivNode1Check,
                binding.ivNode2Check,
                binding.ivNode3Check,
                binding.ivNode4Check,
                binding.ivNode5Check
        };
        this.stepLabels = new TextView[]{
                binding.tvStep1Label,
                binding.tvStep2Label,
                binding.tvStep3Label,
                binding.tvStep4Label,
                binding.tvStep5Label
        };

        configureTrackPivots();
    }

    private void configureTrackPivots() {
        for (View track : progressTracks) {
            track.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                boolean isRtl = v.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                v.setPivotX(isRtl ? v.getWidth() : 0f);
                v.setPivotY(v.getHeight() * 0.5f);
            });
        }
    }

    /**
     * Updates the five-node unified indicator for {@code step} (1..5).
     */
    public void setStep(int step, boolean animate) {
        int clampedStep = Math.max(1, Math.min(TOTAL_STEPS, step));
        if (clampedStep == currentStep) {
            return;
        }

        int previousStep = currentStep;
        boolean shouldAnimate = animate && previousStep != -1 && UiUtils.areAnimationsEnabled(context);
        currentStep = clampedStep;

        binding.stepperRoot.setContentDescription(
                context.getString(R.string.cd_app_stepper, stepLabels[clampedStep - 1].getText())
        );

        for (int i = 0; i < progressTracks.length; i++) {
            boolean filled = (i + 1) < clampedStep;
            updateTrack(progressTracks[i], filled, shouldAnimate);
        }

        for (int i = 0; i < TOTAL_STEPS; i++) {
            updateNode(i, clampedStep, previousStep, shouldAnimate);
        }
    }

    private void updateTrack(@NonNull View progressView, boolean filled, boolean animate) {
        float targetScaleX = filled ? 1f : 0f;
        progressView.animate().cancel();
        boolean isRtl = progressView.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        progressView.setPivotX(isRtl ? progressView.getWidth() : 0f);
        progressView.setPivotY(progressView.getHeight() * 0.5f);

        if (animate) {
            progressView.animate()
                    .scaleX(targetScaleX)
                    .setDuration(STEP_ANIM_DURATION_MS)
                    .setInterpolator(interpolator)
                    .start();
        } else {
            progressView.setScaleX(targetScaleX);
        }
    }

    private void updateNode(
            int index,
            int activeStep,
            int previousStep,
            boolean animate
    ) {
        int stepNumber = index + 1;
        boolean isCompleted = stepNumber < activeStep;
        boolean isActive = stepNumber == activeStep;

        boolean wasCompleted = previousStep != -1 && stepNumber < previousStep;
        boolean wasActive = stepNumber == previousStep;

        View haloView = nodeHalos[index];
        View circleBgView = nodeBgs[index];
        View dotView = nodeDots[index];
        ImageView checkView = nodeChecks[index];
        TextView labelView = stepLabels[index];

        circleBgView.setBackgroundResource(
                (isCompleted || isActive)
                        ? R.drawable.bg_stepper_node_accent
                        : R.drawable.bg_stepper_node_upcoming
        );

        float targetHaloAlpha = isActive ? 1f : 0f;
        float targetHaloScale = isActive ? 1f : 0.72f;
        float targetDotAlpha = isActive ? 1f : 0f;
        float targetDotScale = isActive ? 1f : 0.5f;
        float targetCheckAlpha = isCompleted ? 1f : 0f;
        float targetCheckScale = isCompleted ? 1f : 0.55f;

        haloView.animate().cancel();
        dotView.animate().cancel();
        checkView.animate().cancel();
        circleBgView.animate().cancel();

        if (animate) {
            haloView.animate()
                    .alpha(targetHaloAlpha)
                    .scaleX(targetHaloScale)
                    .scaleY(targetHaloScale)
                    .setDuration(STEP_ANIM_DURATION_MS)
                    .setInterpolator(interpolator)
                    .start();

            dotView.animate()
                    .alpha(targetDotAlpha)
                    .scaleX(targetDotScale)
                    .scaleY(targetDotScale)
                    .setDuration(STEP_ANIM_DURATION_MS)
                    .setInterpolator(interpolator)
                    .start();

            checkView.animate()
                    .alpha(targetCheckAlpha)
                    .scaleX(targetCheckScale)
                    .scaleY(targetCheckScale)
                    .setDuration(STEP_ANIM_DURATION_MS)
                    .setInterpolator(interpolator)
                    .start();

            boolean enteredAccentState = (isActive && !wasActive) || (isCompleted && !wasCompleted);
            if (enteredAccentState) {
                circleBgView.setScaleX(0.90f);
                circleBgView.setScaleY(0.90f);
                circleBgView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(STEP_ANIM_DURATION_MS)
                        .setInterpolator(interpolator)
                        .start();
            } else {
                circleBgView.setScaleX(1f);
                circleBgView.setScaleY(1f);
            }
        } else {
            haloView.setAlpha(targetHaloAlpha);
            haloView.setScaleX(targetHaloScale);
            haloView.setScaleY(targetHaloScale);
            dotView.setAlpha(targetDotAlpha);
            dotView.setScaleX(targetDotScale);
            dotView.setScaleY(targetDotScale);
            checkView.setAlpha(targetCheckAlpha);
            checkView.setScaleX(targetCheckScale);
            checkView.setScaleY(targetCheckScale);
            circleBgView.setScaleX(1f);
            circleBgView.setScaleY(1f);
        }

        if (labelColorAnimators[index] != null) {
            labelColorAnimators[index].cancel();
            labelColorAnimators[index] = null;
        }

        int targetColor = isActive ? activeLabelColor : inactiveLabelColor;
        labelView.setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
        if (animate) {
            int startColor = labelView.getCurrentTextColor();
            if (startColor != targetColor) {
                ValueAnimator colorAnim = ValueAnimator.ofObject(
                        new ArgbEvaluator(),
                        startColor,
                        targetColor
                );
                colorAnim.setDuration(STEP_ANIM_DURATION_MS);
                colorAnim.setInterpolator(interpolator);
                colorAnim.addUpdateListener(anim ->
                        labelView.setTextColor((int) anim.getAnimatedValue())
                );
                labelColorAnimators[index] = colorAnim;
                colorAnim.start();
            }
        } else {
            labelView.setTextColor(targetColor);
        }
    }

    public void destroy() {
        for (View track : progressTracks) {
            track.animate().cancel();
        }
        for (int i = 0; i < TOTAL_STEPS; i++) {
            nodeHalos[i].animate().cancel();
            nodeBgs[i].animate().cancel();
            nodeDots[i].animate().cancel();
            nodeChecks[i].animate().cancel();
            if (labelColorAnimators[i] != null) {
                labelColorAnimators[i].cancel();
                labelColorAnimators[i] = null;
            }
        }
    }
}
