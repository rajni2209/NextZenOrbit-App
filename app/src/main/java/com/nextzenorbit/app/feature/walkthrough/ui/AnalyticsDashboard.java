package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentWalkthroughAnalyticsDashboardBinding;
import com.nextzenorbit.app.feature.walkthrough.model.AnalyticsMetricItem;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Container card presenting the Orbit Analytics preview header, curved
 * {@link AnimatedMomentumChart}, and three {@link AnalyticsMetricCard} counters.
 */
public class AnalyticsDashboard extends FrameLayout {

    private static final long DASHBOARD_ENTRANCE_MS = 260L;

    private final ComponentWalkthroughAnalyticsDashboardBinding binding;
    private final List<AnalyticsMetricCard> metricCards = new ArrayList<>();
    private final float slideOffsetPx;

    public AnalyticsDashboard(@NonNull Context context) {
        this(context, null);
    }

    public AnalyticsDashboard(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AnalyticsDashboard(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = ComponentWalkthroughAnalyticsDashboardBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
        slideOffsetPx = getResources().getDimension(R.dimen.splash_reveal_translation_y);
        populateMetricCards();
    }

    private void populateMetricCards() {
        List<AnalyticsMetricItem> items = WalkthroughConfig.getAnalyticsMetrics();
        int columns = Math.max(1, getResources().getInteger(R.integer.walkthrough_metric_columns));
        int gap = getResources().getDimensionPixelSize(R.dimen.walkthrough_metric_grid_gap);

        LinearLayout container = binding.llAnalyticsMetricsContainer;
        container.removeAllViews();
        metricCards.clear();

        if (columns <= 1) {
            for (int i = 0; i < items.size(); i++) {
                AnalyticsMetricCard card = createMetricCard(items.get(i));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                if (i > 0) {
                    params.topMargin = gap;
                }
                card.setLayoutParams(params);
                metricCards.add(card);
                container.addView(card);
            }
            return;
        }

        LinearLayout horizontalRow = new LinearLayout(getContext());
        horizontalRow.setOrientation(LinearLayout.HORIZONTAL);
        horizontalRow.setBaselineAligned(false);
        horizontalRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        for (int i = 0; i < items.size(); i++) {
            AnalyticsMetricCard card = createMetricCard(items.get(i));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1f
            );
            if (i > 0) {
                params.setMarginStart(gap);
            }
            card.setLayoutParams(params);
            metricCards.add(card);
            horizontalRow.addView(card);
        }
        container.addView(horizontalRow);
    }

    @NonNull
    private AnalyticsMetricCard createMetricCard(@NonNull AnalyticsMetricItem item) {
        AnalyticsMetricCard card = new AnalyticsMetricCard(getContext());
        card.bind(item);
        return card;
    }

    public void setChartHeightPx(int heightPx) {
        if (heightPx <= 0) {
            return;
        }
        ViewGroup.LayoutParams params =
                binding.includeMomentumChart.animatedMomentumChart.getLayoutParams();
        if (params != null && params.height != heightPx) {
            params.height = heightPx;
            binding.includeMomentumChart.animatedMomentumChart.setLayoutParams(params);
        }
    }

    public void prepareForEntrance() {
        cancelAnimations();
        setAlpha(0f);
        setTranslationY(slideOffsetPx);
        binding.includeMomentumChart.animatedMomentumChart.resetHidden();
        for (AnalyticsMetricCard card : metricCards) {
            card.resetCounter();
        }
    }

    public void playEntranceAndDataAnimations(boolean animate) {
        cancelAnimations();
        if (!animate) {
            setAlpha(1f);
            setTranslationY(0f);
            binding.includeMomentumChart.animatedMomentumChart.animateDraw(false);
            for (AnalyticsMetricCard card : metricCards) {
                card.animateCounter(false);
            }
            return;
        }

        animate().alpha(1f)
                .translationY(0f)
                .setStartDelay(120L)
                .setDuration(DASHBOARD_ENTRANCE_MS)
                .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                .start();

        binding.includeMomentumChart.animatedMomentumChart.animateDraw(true);
        for (AnalyticsMetricCard card : metricCards) {
            card.animateCounter(true);
        }
    }

    public void cancelAnimations() {
        animate().cancel();
        binding.includeMomentumChart.animatedMomentumChart.cancelAnimation();
        for (AnalyticsMetricCard card : metricCards) {
            card.cancelCounter();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimations();
        super.onDetachedFromWindow();
    }
}
