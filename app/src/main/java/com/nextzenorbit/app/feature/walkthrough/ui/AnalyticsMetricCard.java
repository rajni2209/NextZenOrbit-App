package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.databinding.ComponentWalkthroughAnalyticsMetricCardBinding;
import com.nextzenorbit.app.feature.walkthrough.model.AnalyticsMetricItem;

/**
 * Compact informational metric card pairing a label with an {@link AnimatedCounter}.
 */
public class AnalyticsMetricCard extends FrameLayout {

    private final ComponentWalkthroughAnalyticsMetricCardBinding binding;

    public AnalyticsMetricCard(@NonNull Context context) {
        this(context, null);
    }

    public AnalyticsMetricCard(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AnalyticsMetricCard(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = ComponentWalkthroughAnalyticsMetricCardBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
    }

    public void bind(@NonNull AnalyticsMetricItem item) {
        binding.tvMetricLabel.setText(item.getLabelRes());
        binding.tvMetricValue.bindMetric(item);
    }

    public void resetCounter() {
        binding.tvMetricValue.resetToInitialValue();
    }

    public void animateCounter(boolean animate) {
        binding.tvMetricValue.animateToTarget(animate);
    }

    public void cancelCounter() {
        binding.tvMetricValue.cancelAnimation();
    }
}
