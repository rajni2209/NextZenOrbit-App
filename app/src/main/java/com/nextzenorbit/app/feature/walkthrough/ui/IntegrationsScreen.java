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
import com.nextzenorbit.app.databinding.LayoutWalkthroughIntegrationsBinding;

/**
 * Fourth walkthrough screen ("Integrations") presenting workflow integration highlights
 * and a responsive four-card grid with reading-order staggered entrance animations.
 */
public class IntegrationsScreen extends FrameLayout implements WalkthroughPageScreen {

    private static final long INTRO_FADE_MS = 220L;

    private final LayoutWalkthroughIntegrationsBinding binding;
    private final int baseCapabilitiesTopGapPx;
    private final int baseGridTopGapPx;
    private final int baseCapabilityRowGapPx;
    private final int maxCapabilityRowGapPx;
    private final int baseCardMinHeightPx;
    private final int compactCardMinHeightPx;
    private final int maxCardHeightPx;
    private final int baseCardPaddingPx;
    private final int compactCardPaddingPx;
    private final int baseBottomSpacingPx;
    private final int minBottomSpacingPx;
    private final int maxBottomSpacingPx;

    @Nullable
    private View.OnLayoutChangeListener headingLayoutListener;
    private int lastAdaptedWidth = -1;
    private int lastAdaptedHeight = -1;
    private int resolvedCardMinHeightPx;

    public IntegrationsScreen(@NonNull Context context) {
        this(context, null);
    }

    public IntegrationsScreen(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public IntegrationsScreen(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        baseCapabilitiesTopGapPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integrations_capabilities_top_gap
        );
        baseGridTopGapPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integrations_grid_top_gap
        );
        baseCapabilityRowGapPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integrations_capability_gap
        );
        maxCapabilityRowGapPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integrations_capability_max_gap
        );
        baseCardMinHeightPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integration_card_min_height
        );
        compactCardMinHeightPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integration_card_compact_min_height
        );
        maxCardHeightPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integration_card_max_height
        );
        baseCardPaddingPx = getResources().getDimensionPixelSize(R.dimen.walkthrough_card_padding);
        compactCardPaddingPx = getResources().getDimensionPixelSize(R.dimen.spacing_md);
        baseBottomSpacingPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integrations_content_bottom_spacing
        );
        minBottomSpacingPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integrations_min_bottom_spacing
        );
        maxBottomSpacingPx = getResources().getDimensionPixelSize(
                R.dimen.walkthrough_integrations_max_bottom_spacing
        );
        resolvedCardMinHeightPx = baseCardMinHeightPx;

        binding = LayoutWalkthroughIntegrationsBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
        headingLayoutListener = GradientTextHelper.applyHighlightGradient(
                binding.tvIntegrationsHeading,
                R.string.walkthrough_integrations_heading,
                R.string.walkthrough_integrations_heading_highlight
        );
        prepareEntranceState();
    }

    private void prepareEntranceState() {
        if (!UiUtils.areAnimationsEnabled(getContext())) {
            onScreenBecameActive();
            return;
        }
        cancelPageAnimations();
        binding.llIntegrationsBadge.setAlpha(0f);
        binding.tvIntegrationsHeading.setAlpha(0f);
        binding.tvIntegrationsDescription.setAlpha(0f);
        binding.integrationCapabilities.prepareForEntrance();
        binding.integrationGrid.prepareForEntrance();
    }

    /**
     * Dynamically tunes vertical spacing and integration card sizing to fit available viewport
     * height while preserving consistent top alignment and scrolling fallback on tight displays.
     */
    @Override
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
                baseGridTopGapPx,
                baseCapabilityRowGapPx,
                baseCardMinHeightPx,
                baseCardPaddingPx,
                baseBottomSpacingPx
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

        int capTopExtra = Math.min(baseCapabilitiesTopGapPx / 3, remaining / 5);
        remaining -= capTopExtra;

        int gridTopExtra = Math.min(baseGridTopGapPx / 2, remaining / 4);
        remaining -= gridTopExtra;

        int cardExtraPerRow = Math.min(
                Math.max(0, maxCardHeightPx - baseCardMinHeightPx),
                remaining / 2
        );
        remaining -= cardExtraPerRow * 2;

        int bottomExtra = Math.min(
                Math.max(0, maxBottomSpacingPx - baseBottomSpacingPx),
                remaining
        );

        applySpacingState(
                baseCapabilitiesTopGapPx + capTopExtra,
                baseGridTopGapPx + gridTopExtra,
                baseCapabilityRowGapPx + capRowExtraEach,
                baseCardMinHeightPx + cardExtraPerRow,
                baseCardPaddingPx,
                baseBottomSpacingPx + bottomExtra
        );
    }

    private void compactOverflow(int excessPx) {
        int remaining = excessPx;

        int cardHeightDropPerRow = Math.min(
                Math.max(0, baseCardMinHeightPx - compactCardMinHeightPx),
                (remaining + 1) / 2
        );
        remaining = Math.max(0, remaining - cardHeightDropPerRow * 2);

        int paddingDropPerSide = Math.min(
                Math.max(0, baseCardPaddingPx - compactCardPaddingPx),
                (remaining + 3) / 4
        );
        remaining = Math.max(0, remaining - paddingDropPerSide * 4);

        int gridTopDrop = Math.min(baseGridTopGapPx / 3, remaining);
        remaining -= gridTopDrop;

        int capTopDrop = Math.min(baseCapabilitiesTopGapPx / 3, remaining);
        remaining -= capTopDrop;

        int bottomDrop = Math.min(
                Math.max(0, baseBottomSpacingPx - minBottomSpacingPx),
                remaining
        );

        applySpacingState(
                baseCapabilitiesTopGapPx - capTopDrop,
                baseGridTopGapPx - gridTopDrop,
                baseCapabilityRowGapPx,
                baseCardMinHeightPx - cardHeightDropPerRow,
                baseCardPaddingPx - paddingDropPerSide,
                baseBottomSpacingPx - bottomDrop
        );
    }

    private void applySpacingState(
            int capabilitiesTopGapPx,
            int gridTopGapPx,
            int capabilityRowGapPx,
            int cardMinHeightPx,
            int cardPaddingVerticalPx,
            int bottomSpacingPx
    ) {
        resolvedCardMinHeightPx = cardMinHeightPx;
        setTopMargin(binding.integrationCapabilities, capabilitiesTopGapPx);
        setTopMargin(binding.integrationGrid, gridTopGapPx);
        binding.integrationCapabilities.setRowGapPx(capabilityRowGapPx);
        binding.integrationGrid.applyCardMetrics(cardMinHeightPx, cardPaddingVerticalPx);

        View root = binding.integrationsScreenRoot;
        if (root.getPaddingBottom() != bottomSpacingPx) {
            root.setPaddingRelative(
                    root.getPaddingStart(),
                    root.getPaddingTop(),
                    root.getPaddingEnd(),
                    bottomSpacingPx
            );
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

    private static void setTopMargin(@NonNull View view, int topMarginPx) {
        MarginLayoutParams params = (MarginLayoutParams) view.getLayoutParams();
        if (params != null && params.topMargin != topMarginPx) {
            params.topMargin = topMarginPx;
            view.setLayoutParams(params);
        }
    }

    @Override
    public void onScreenBecameActive() {
        syncViewportFromParentIfNeeded();
        binding.integrationGrid.post(
                () -> binding.integrationGrid.equalizeCardHeights(resolvedCardMinHeightPx)
        );

        boolean animate = UiUtils.areAnimationsEnabled(getContext());
        if (!animate) {
            binding.llIntegrationsBadge.setAlpha(1f);
            binding.tvIntegrationsHeading.setAlpha(1f);
            binding.tvIntegrationsDescription.setAlpha(1f);
            binding.integrationCapabilities.playEntranceAnimation(false);
            binding.integrationGrid.playEntranceAnimation(false);
            return;
        }

        binding.llIntegrationsBadge.animate()
                .alpha(1f)
                .setDuration(INTRO_FADE_MS)
                .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                .start();
        binding.tvIntegrationsHeading.animate()
                .alpha(1f)
                .setStartDelay(25L)
                .setDuration(INTRO_FADE_MS)
                .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                .start();
        binding.tvIntegrationsDescription.animate()
                .alpha(1f)
                .setStartDelay(55L)
                .setDuration(INTRO_FADE_MS)
                .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                .start();

        binding.integrationCapabilities.playEntranceAnimation(true);
        binding.integrationGrid.playEntranceAnimation(true);
    }

    @Override
    public void cancelPageAnimations() {
        binding.llIntegrationsBadge.animate().cancel();
        binding.tvIntegrationsHeading.animate().cancel();
        binding.tvIntegrationsDescription.animate().cancel();
        binding.integrationCapabilities.cancelAnimations();
        binding.integrationGrid.cancelAnimations();
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelPageAnimations();
        if (headingLayoutListener != null) {
            binding.tvIntegrationsHeading.removeOnLayoutChangeListener(headingLayoutListener);
            headingLayoutListener = null;
        }
        super.onDetachedFromWindow();
    }
}
