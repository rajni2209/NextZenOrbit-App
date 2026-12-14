package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.databinding.ComponentWalkthroughFeatureCardBinding;
import com.nextzenorbit.app.feature.walkthrough.model.FeatureCardItem;

/**
 * Reusable informational feature card used inside the walkthrough feature grid.
 */
public class FeatureCard extends FrameLayout {

    private final ComponentWalkthroughFeatureCardBinding binding;

    public FeatureCard(@NonNull Context context) {
        this(context, null);
    }

    public FeatureCard(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FeatureCard(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        binding = ComponentWalkthroughFeatureCardBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
    }

    /**
     * Binds icon, title, and description resources to this informational card.
     */
    public void bind(@NonNull FeatureCardItem item) {
        binding.ivFeatureIcon.setImageResource(item.getIconRes());
        binding.tvFeatureTitle.setText(item.getTitleRes());
        binding.tvFeatureDescription.setText(item.getDescriptionRes());
    }

    /**
     * Enforces a consistent minimum height across cards in the responsive grid.
     */
    public void applyMinimumHeight(int minHeightPx) {
        binding.featureCardContainer.setMinimumHeight(minHeightPx);
    }
}
