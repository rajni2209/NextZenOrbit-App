package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.databinding.LayoutWalkthroughPremiumFeaturesBinding;
import com.nextzenorbit.app.feature.walkthrough.model.FeatureCardItem;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * First walkthrough screen presenting NextZen Orbit's six core platform capabilities in a
 * responsive two-column grid (adapting cleanly to single column on ultra-narrow displays).
 */
public class PremiumFeaturesScreen extends FrameLayout {

    private final LayoutWalkthroughPremiumFeaturesBinding binding;
    private final List<FeatureCard> renderedCards = new ArrayList<>();
    @Nullable
    private View.OnLayoutChangeListener headingLayoutListener;

    public PremiumFeaturesScreen(@NonNull Context context) {
        this(context, null);
    }

    public PremiumFeaturesScreen(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PremiumFeaturesScreen(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = LayoutWalkthroughPremiumFeaturesBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
        headingLayoutListener = GradientTextHelper.applyHighlightGradient(
                binding.tvWalkthroughHeading,
                R.string.walkthrough_premium_heading,
                R.string.walkthrough_premium_heading_highlight
        );
        populateFeatureGrid();
    }

    private void populateFeatureGrid() {
        List<FeatureCardItem> items = WalkthroughConfig.getPremiumFeatures();
        int columns = Math.max(1, getResources().getInteger(R.integer.walkthrough_feature_columns));
        int gridGap = getResources().getDimensionPixelSize(R.dimen.walkthrough_card_grid_gap);

        LinearLayout gridContainer = binding.llFeatureCardsGrid;
        gridContainer.removeAllViews();
        renderedCards.clear();

        for (int rowStart = 0; rowStart < items.size(); rowStart += columns) {
            LinearLayout rowLayout = new LinearLayout(getContext());
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setBaselineAligned(false);
            rowLayout.setClipChildren(false);
            rowLayout.setClipToPadding(false);

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            if (rowStart > 0) {
                rowParams.topMargin = gridGap;
            }
            rowLayout.setLayoutParams(rowParams);

            for (int col = 0; col < columns; col++) {
                int itemIndex = rowStart + col;
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        columns == 1 ? LinearLayout.LayoutParams.MATCH_PARENT : 0,
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        columns == 1 ? 0f : 1f
                );
                if (col > 0) {
                    cardParams.setMarginStart(gridGap);
                }

                if (itemIndex < items.size()) {
                    FeatureCard card = new FeatureCard(getContext());
                    card.bind(items.get(itemIndex));
                    card.setLayoutParams(cardParams);
                    renderedCards.add(card);
                    rowLayout.addView(card);
                } else if (columns > 1) {
                    View spacer = new View(getContext());
                    spacer.setVisibility(View.INVISIBLE);
                    spacer.setLayoutParams(cardParams);
                    rowLayout.addView(spacer);
                }
            }
            gridContainer.addView(rowLayout);
        }

        // Equalize card heights across all rows on multi-column grids for visual symmetry
        if (columns > 1 && !renderedCards.isEmpty()) {
            gridContainer.post(this::equalizeCardHeights);
        }
    }

    private void equalizeCardHeights() {
        int maxCardHeight = getResources().getDimensionPixelSize(R.dimen.walkthrough_card_min_height);
        for (FeatureCard card : renderedCards) {
            if (card.getHeight() > maxCardHeight) {
                maxCardHeight = card.getHeight();
            }
        }
        for (FeatureCard card : renderedCards) {
            card.applyMinimumHeight(maxCardHeight);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (headingLayoutListener != null) {
            binding.tvWalkthroughHeading.removeOnLayoutChangeListener(headingLayoutListener);
            headingLayoutListener = null;
        }
        super.onDetachedFromWindow();
    }
}
