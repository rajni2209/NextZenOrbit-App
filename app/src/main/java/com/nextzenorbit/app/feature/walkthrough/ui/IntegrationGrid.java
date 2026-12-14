package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.feature.walkthrough.model.FeatureCardItem;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Responsive two-column, two-row integration card grid with uniform card sizing
 * and reading-order staggered entrance animations.
 */
public class IntegrationGrid extends LinearLayout {

    private static final long CARD_BASE_DELAY_MS = 100L;
    private static final long CARD_STAGGER_MS = 70L;
    private static final long CARD_ENTRANCE_MS = 240L;

    private final List<IntegrationCard> cards = new ArrayList<>();
    private final float slideOffsetPx;
    private final int columns;

    public IntegrationGrid(@NonNull Context context) {
        this(context, null);
    }

    public IntegrationGrid(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public IntegrationGrid(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        setOrientation(VERTICAL);
        setClipChildren(false);
        setClipToPadding(false);
        slideOffsetPx = getResources().getDimension(R.dimen.splash_reveal_translation_y);
        columns = Math.max(1, getResources().getInteger(R.integer.walkthrough_feature_columns));
        populateGrid();
    }

    private void populateGrid() {
        removeAllViews();
        cards.clear();
        List<FeatureCardItem> items = WalkthroughConfig.getIntegrationCards();
        int gridGap = getResources().getDimensionPixelSize(R.dimen.walkthrough_card_grid_gap);
        int baseMinHeight = getResources().getDimensionPixelSize(R.dimen.walkthrough_integration_card_min_height);

        for (int rowStart = 0; rowStart < items.size(); rowStart += columns) {
            LinearLayout rowLayout = new LinearLayout(getContext());
            rowLayout.setOrientation(HORIZONTAL);
            rowLayout.setBaselineAligned(false);
            rowLayout.setClipChildren(false);
            rowLayout.setClipToPadding(false);

            LayoutParams rowParams = new LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
            );
            if (rowStart > 0) {
                rowParams.topMargin = gridGap;
            }
            rowLayout.setLayoutParams(rowParams);

            for (int col = 0; col < columns; col++) {
                int itemIndex = rowStart + col;
                LayoutParams cardParams = new LayoutParams(
                        columns == 1 ? LayoutParams.MATCH_PARENT : 0,
                        LayoutParams.MATCH_PARENT,
                        columns == 1 ? 0f : 1f
                );
                if (col > 0) {
                    cardParams.setMarginStart(gridGap);
                }

                if (itemIndex < items.size()) {
                    IntegrationCard card = new IntegrationCard(getContext());
                    card.bind(items.get(itemIndex));
                    card.applyMinimumHeight(baseMinHeight);
                    card.setLayoutParams(cardParams);
                    cards.add(card);
                    rowLayout.addView(card);
                } else if (columns > 1) {
                    View spacer = new View(getContext());
                    spacer.setVisibility(INVISIBLE);
                    spacer.setLayoutParams(cardParams);
                    rowLayout.addView(spacer);
                }
            }
            addView(rowLayout);
        }
    }

    public void applyCardMetrics(int minHeightPx, int verticalPaddingPx) {
        for (IntegrationCard card : cards) {
            card.applyMinimumHeight(minHeightPx);
            card.applyVerticalPadding(verticalPaddingPx);
        }
    }

    public void equalizeCardHeights(int targetMinHeightPx) {
        if (columns <= 1 || cards.isEmpty()) {
            return;
        }
        int uniformHeight = targetMinHeightPx;
        for (IntegrationCard card : cards) {
            if (card.getHeight() > uniformHeight) {
                uniformHeight = card.getHeight();
            }
        }
        for (IntegrationCard card : cards) {
            card.applyMinimumHeight(uniformHeight);
        }
    }

    public void prepareForEntrance() {
        cancelAnimations();
        for (IntegrationCard card : cards) {
            card.setAlpha(0f);
            card.setTranslationY(slideOffsetPx);
        }
    }

    public void playEntranceAnimation(boolean animate) {
        cancelAnimations();
        if (!animate) {
            for (IntegrationCard card : cards) {
                card.setAlpha(1f);
                card.setTranslationY(0f);
            }
            return;
        }
        for (int i = 0; i < cards.size(); i++) {
            cards.get(i).animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(CARD_BASE_DELAY_MS + i * CARD_STAGGER_MS)
                    .setDuration(CARD_ENTRANCE_MS)
                    .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                    .start();
        }
    }

    public void cancelAnimations() {
        for (IntegrationCard card : cards) {
            card.animate().cancel();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimations();
        super.onDetachedFromWindow();
    }
}
