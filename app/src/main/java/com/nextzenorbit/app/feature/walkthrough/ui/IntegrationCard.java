package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.databinding.ComponentWalkthroughFeatureCardBinding;
import com.nextzenorbit.app.feature.walkthrough.model.FeatureCardItem;

/**
 * Informational card inside the Integrations walkthrough grid reusing the platform's
 * walkthrough card visual surface while preserving brand asset colors and dynamic sizing.
 */
public class IntegrationCard extends FrameLayout {

    private final ComponentWalkthroughFeatureCardBinding binding;
    private final int defaultHorizontalPaddingPx;
    private final int defaultIconPaddingPx;
    private final int brandLogoPaddingPx;

    public IntegrationCard(@NonNull Context context) {
        this(context, null);
    }

    public IntegrationCard(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public IntegrationCard(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        defaultHorizontalPaddingPx = getResources().getDimensionPixelSize(R.dimen.walkthrough_card_padding);
        defaultIconPaddingPx = getResources().getDimensionPixelSize(R.dimen.walkthrough_icon_padding);
        brandLogoPaddingPx = getResources().getDimensionPixelSize(R.dimen.walkthrough_integration_logo_padding);
        binding = ComponentWalkthroughFeatureCardBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
    }

    /**
     * Binds icon, title, and description resources while keeping brand logo colors untinted.
     */
    public void bind(@NonNull FeatureCardItem item) {
        binding.ivFeatureIcon.clearColorFilter();
        binding.ivFeatureIcon.setImageResource(item.getIconRes());
        int iconPadding = item.getIconRes() == R.drawable.logo_nextzen_orbit_icon
                ? brandLogoPaddingPx
                : defaultIconPaddingPx;
        binding.flFeatureIconContainer.setPadding(iconPadding, iconPadding, iconPadding, iconPadding);
        binding.tvFeatureTitle.setText(item.getTitleRes());
        binding.tvFeatureDescription.setText(item.getDescriptionRes());
    }

    public void applyMinimumHeight(int minHeightPx) {
        if (binding.featureCardContainer.getMinimumHeight() != minHeightPx) {
            binding.featureCardContainer.setMinimumHeight(minHeightPx);
        }
    }

    public void applyVerticalPadding(int paddingVerticalPx) {
        LinearLayout container = binding.featureCardContainer;
        if (container.getPaddingTop() != paddingVerticalPx
                || container.getPaddingBottom() != paddingVerticalPx) {
            container.setPaddingRelative(
                    defaultHorizontalPaddingPx,
                    paddingVerticalPx,
                    defaultHorizontalPaddingPx,
                    paddingVerticalPx
            );
        }
    }
}
