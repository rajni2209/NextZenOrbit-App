package com.nextzenorbit.app.feature.walkthrough.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.feature.walkthrough.model.AnalyticsMetricItem;

import java.util.Locale;

/**
 * Lightweight animated numeric counter formatting integers, signed percentages, and decimals.
 */
public class AnimatedCounter extends AppCompatTextView {

    private static final long COUNTER_DURATION_MS = 1200L;

    @Nullable
    private ValueAnimator counterAnimator;
    @Nullable
    private AnalyticsMetricItem currentMetric;

    public AnimatedCounter(@NonNull Context context) {
        super(context);
    }

    public AnimatedCounter(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public AnimatedCounter(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * Binds the metric formatting spec and initializes display to zero.
     */
    public void bindMetric(@NonNull AnalyticsMetricItem item) {
        this.currentMetric = item;
        resetToInitialValue();
    }

    /**
     * Resets the displayed text to 0 (preserving prefix, decimal precision, and suffix).
     */
    public void resetToInitialValue() {
        cancelAnimation();
        if (currentMetric != null) {
            setText(formatValue(currentMetric, 0f));
        }
    }

    /**
     * Animates the counter smoothly from 0 to the metric's target value.
     */
    public void animateToTarget(boolean animate) {
        if (currentMetric == null) {
            return;
        }
        cancelAnimation();
        if (!animate) {
            setText(formatValue(currentMetric, currentMetric.getTargetValue()));
            return;
        }

        final AnalyticsMetricItem metric = currentMetric;
        setText(formatValue(metric, 0f));
        counterAnimator = ValueAnimator.ofFloat(0f, metric.getTargetValue());
        counterAnimator.setDuration(COUNTER_DURATION_MS);
        counterAnimator.setInterpolator(UiUtils.DECELERATE_INTERPOLATOR);
        counterAnimator.addUpdateListener(animation -> {
            float current = (float) animation.getAnimatedValue();
            setText(formatValue(metric, current));
        });
        counterAnimator.start();
    }

    public void cancelAnimation() {
        if (counterAnimator != null) {
            counterAnimator.cancel();
            counterAnimator = null;
        }
    }

    @NonNull
    private static String formatValue(@NonNull AnalyticsMetricItem item, float value) {
        String formattedNumber;
        if (item.getDecimalPlaces() == 1) {
            formattedNumber = String.format(Locale.US, "%.1f", value);
        } else {
            formattedNumber = String.format(Locale.US, "%d", Math.round(value));
        }
        return item.getPrefix() + formattedNumber + item.getSuffix();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimation();
        super.onDetachedFromWindow();
    }
}
