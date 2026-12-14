package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewParent;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.LayoutWalkthroughAnalyticsBinding;

/**
 * Third walkthrough screen ("Analytics") showcasing capability highlights, the animated
 * Interview Momentum curve, and animated illustrative metric counters.
 */
public class AnalyticsScreen extends FrameLayout implements WalkthroughPageScreen {

    private static final long INTRO_FADE_MS = 220L;

    private final LayoutWalkthroughAnalyticsBinding binding;
    private final int defaultChartHeightPx;
    private final int minChartHeightPx;
    private final int maxChartHeightPx;
    private final int baseCapabilitiesTopGapPx;
    private final int baseDashboardTopGapPx;
    private final int baseCapabilityRowGapPx;
    private final int maxCapabilityRowGapPx;
    private final int baseBottomSpacingPx;
    private final int minBottomSpacingPx;
    private final int maxBottomSpacingPx;
    @Nullable
    private View.OnLayoutChangeListener headingLayoutListener;
    private int lastAdaptedWidth = -1;
    private int lastAdaptedHeight = -1;

    public AnalyticsScreen(@NonNull Context context) {
        this(context, null);
    }

    public AnalyticsScreen(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AnalyticsScreen(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        defaultChartHeightPx = getResources().getDimensionPixelSize(R.dimen.walkthrough_chart_height);
        minChartHeightPx = getResources().getDimensionPixelSize(R.dimen.walkthrough_chart_min_height);
        maxChartHeightPx = getResources().getDimensionPixelSize(R.dimen.walkthrough_chart_max_height);
        baseCapabilitiesTopGapPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_analytics_capabilities_top_gap
        );
        baseDashboardTopGapPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_analytics_dashboard_top_gap
        );
        baseCapabilityRowGapPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_analytics_capability_gap
        );
        maxCapabilityRowGapPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_analytics_capability_max_gap
        );
        baseBottomSpacingPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_analytics_content_bottom_spacing
        );
        minBottomSpacingPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_analytics_min_bottom_spacing
        );
        maxBottomSpacingPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_analytics_max_bottom_spacing
        );
        binding = LayoutWalkthroughAnalyticsBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
        headingLayoutListener = GradientTextHelper.applyHighlightGradient(
                binding.tvAnalyticsHeading,
                R.string.walkthrough_analytics_heading,
                R.string.walkthrough_analytics_heading_highlight
        );
        prepareEntranceState();
    }

    /**
     * Dynamically adapts Screen 3 vertical spacing and chart height to the available viewport
     * between the fixed header and bottom navigation while keeping top badge alignment identical
     * to Screen 1 and Screen 2 and preserving scrolling fallback on tiny/high-font-scale screens.
     */
    public void adaptToViewport(int viewportWidthPx, int viewportHeightPx) {
        if (viewportWidthPx <= 0 || viewportHeightPx <= 0) {
            return;
        }
        if (lastAdaptedWidth == viewportWidthPx && lastAdaptedHeight == viewportHeightPx) {
            return;
        }
        lastAdaptedWidth = viewportWidthPx;
        lastAdaptedHeight = viewportHeightPx;

        applySpacingState(
                baseCapabilitiesTopGapPx,
                baseDashboardTopGapPx,
                baseCapabilityRowGapPx,
                baseBottomSpacingPx,
                defaultChartHeightPx
        );
        int widthSpec = MeasureSpec.makeMeasureSpec(viewportWidthPx, MeasureSpec.EXACTLY);
        int heightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        measure(widthSpec, heightSpec);

        int naturalHeight = getMeasuredHeight();
        if (naturalHeight <= viewportHeightPx) {
            distributeHeadroom(viewportHeightPx - naturalHeight);
        } else {
            compactOverflow(naturalHeight - viewportHeightPx);
        }
    }

    private void distributeHeadroom(int headroomPx) {
        if (headroomPx <= 0) {
            return;
        }
        int remaining = headroomPx;

        int capRowExtraMax = Math.max(0, maxCapabilityRowGapPx - baseCapabilityRowGapPx);
        int capRowExtraEach = Math.min(capRowExtraMax, remaining / 6);
        remaining -= capRowExtraEach * 2;

        int capTopExtra = Math.min(baseCapabilitiesTopGapPx / 2, remaining / 4);
        remaining -= capTopExtra;

        int dashTopExtra = Math.min(baseDashboardTopGapPx / 2, remaining / 2);
        remaining -= dashTopExtra;

        int chartExtra = Math.min(
                Math.max(0, maxChartHeightPx - defaultChartHeightPx),
                remaining / 2
        );
        remaining -= chartExtra;

        int bottomExtra = Math.min(
                Math.max(0, maxBottomSpacingPx - baseBottomSpacingPx),
                remaining
        );

        applySpacingState(
                baseCapabilitiesTopGapPx + capTopExtra,
                baseDashboardTopGapPx + dashTopExtra,
                baseCapabilityRowGapPx + capRowExtraEach,
                baseBottomSpacingPx + bottomExtra,
                defaultChartHeightPx + chartExtra
        );
    }

    private void compactOverflow(int excessPx) {
        int remaining = excessPx;

        int chartShrink = Math.min(Math.max(0, defaultChartHeightPx - minChartHeightPx), remaining);
        remaining -= chartShrink;

        int dashReduction = Math.min(baseDashboardTopGapPx / 3, remaining);
        remaining -= dashReduction;

        int capReduction = Math.min(baseCapabilitiesTopGapPx / 3, remaining);
        remaining -= capReduction;

        int bottomReduction = Math.min(
                Math.max(0, baseBottomSpacingPx - minBottomSpacingPx),
                remaining
        );

        applySpacingState(
                baseCapabilitiesTopGapPx - capReduction,
                baseDashboardTopGapPx - dashReduction,
                baseCapabilityRowGapPx,
                baseBottomSpacingPx - bottomReduction,
                defaultChartHeightPx - chartShrink
        );
    }

    private void applySpacingState(
            int capabilitiesTopGapPx,
            int dashboardTopGapPx,
            int capabilityRowGapPx,
            int bottomSpacingPx,
            int chartHeightPx
    ) {
        setTopMargin(binding.analyticsCapabilities, capabilitiesTopGapPx);
        setTopMargin(binding.analyticsDashboard, dashboardTopGapPx);
        binding.analyticsCapabilities.setRowGapPx(capabilityRowGapPx);
        binding.analyticsDashboard.setChartHeightPx(chartHeightPx);

        View root = binding.analyticsScreenRoot;
        if (root.getPaddingBottom() != bottomSpacingPx) {
            root.setPaddingRelative(
                    root.getPaddingStart(),
                    root.getPaddingTop(),
                    root.getPaddingEnd(),
                    bottomSpacingPx
            );
        }
    }

    private static void setTopMargin(@NonNull View view, int topMarginPx) {
        MarginLayoutParams params = (MarginLayoutParams) view.getLayoutParams();
        if (params != null && params.topMargin != topMarginPx) {
            params.topMargin = topMarginPx;
            view.setLayoutParams(params);
        }
    }

    private void syncViewportFromParentIfNeeded() {
        ViewParent parent = getParent();
        if (parent instanceof View) {
            View scrollParent = (View) parent;
            if (scrollParent.getWidth() > 0 && scrollParent.getHeight() > 0) {
                adaptToViewport(scrollParent.getWidth(), scrollParent.getHeight());
            }
        }
    }

    private void prepareEntranceState() {
        if (!UiUtils.areAnimationsEnabled(getContext())) {
            onScreenBecameActive();
            return;
        }
        cancelPageAnimations();
        binding.tvAnalyticsHeading.setAlpha(0f);
        binding.tvAnalyticsDescription.setAlpha(0f);
        binding.analyticsCapabilities.prepareForEntrance();
        binding.analyticsDashboard.prepareForEntrance();
    }

    @Override
    public void onScreenBecameActive() {
        syncViewportFromParentIfNeeded();
        boolean animate = UiUtils.areAnimationsEnabled(getContext());
        if (!animate) {
            binding.tvAnalyticsHeading.setAlpha(1f);
            binding.tvAnalyticsDescription.setAlpha(1f);
            binding.analyticsCapabilities.playEntranceAnimation(false);
            binding.analyticsDashboard.playEntranceAndDataAnimations(false);
            return;
        }

        binding.tvAnalyticsHeading.animate()
                .alpha(1f)
                .setDuration(INTRO_FADE_MS)
                .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                .start();
        binding.tvAnalyticsDescription.animate()
                .alpha(1f)
                .setStartDelay(40L)
                .setDuration(INTRO_FADE_MS)
                .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                .start();

        binding.analyticsCapabilities.playEntranceAnimation(true);
        binding.analyticsDashboard.playEntranceAndDataAnimations(true);
    }

    @Override
    public void cancelPageAnimations() {
        binding.tvAnalyticsHeading.animate().cancel();
        binding.tvAnalyticsDescription.animate().cancel();
        binding.analyticsCapabilities.cancelAnimations();
        binding.analyticsDashboard.cancelAnimations();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelPageAnimations();
        if (headingLayoutListener != null) {
            binding.tvAnalyticsHeading.removeOnLayoutChangeListener(headingLayoutListener);
            headingLayoutListener = null;
        }
        super.onDetachedFromWindow();
    }
}
