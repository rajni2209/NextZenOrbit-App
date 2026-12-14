package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentWalkthroughIntegrationCapabilityRowBinding;
import com.nextzenorbit.app.feature.walkthrough.model.CapabilityIndicatorItem;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Uncarded list of integration capability highlights with coloured circular indicators
 * and sequential reveal animations.
 */
public class IntegrationCapabilities extends LinearLayout {

    private static final long ROW_STAGGER_MS = 55L;
    private static final long ROW_ENTRANCE_MS = 210L;

    private final List<View> rowViews = new ArrayList<>();
    private final float slideOffsetPx;

    public IntegrationCapabilities(@NonNull Context context) {
        this(context, null);
    }

    public IntegrationCapabilities(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public IntegrationCapabilities(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        setOrientation(VERTICAL);
        slideOffsetPx = getResources().getDimension(R.dimen.splash_reveal_translation_y);
        populateRows();
    }

    private void populateRows() {
        removeAllViews();
        rowViews.clear();
        LayoutInflater inflater = LayoutInflater.from(getContext());
        List<CapabilityIndicatorItem> items = WalkthroughConfig.getIntegrationCapabilities();
        int rowGap = getResources().getDimensionPixelSize(R.dimen.walkthrough_integrations_capability_gap);

        for (int i = 0; i < items.size(); i++) {
            CapabilityIndicatorItem item = items.get(i);
            ComponentWalkthroughIntegrationCapabilityRowBinding rowBinding =
                    ComponentWalkthroughIntegrationCapabilityRowBinding.inflate(inflater, this, false);
            int dotColor = ContextCompat.getColor(getContext(), item.getDotColorRes());
            ViewCompat.setBackgroundTintList(
                    rowBinding.viewIntegrationCapabilityDot,
                    ColorStateList.valueOf(dotColor)
            );
            rowBinding.tvIntegrationCapabilityText.setText(item.getLabelRes());

            View rowRoot = rowBinding.getRoot();
            LayoutParams params = new LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
            );
            if (i > 0) {
                params.topMargin = rowGap;
            }
            rowRoot.setLayoutParams(params);
            rowViews.add(rowRoot);
            addView(rowRoot);
        }
    }

    public void setRowGapPx(int rowGapPx) {
        if (rowGapPx < 0) {
            return;
        }
        for (int i = 1; i < rowViews.size(); i++) {
            View row = rowViews.get(i);
            LayoutParams params = (LayoutParams) row.getLayoutParams();
            if (params != null && params.topMargin != rowGapPx) {
                params.topMargin = rowGapPx;
                row.setLayoutParams(params);
            }
        }
    }

    public void prepareForEntrance() {
        cancelAnimations();
        for (View row : rowViews) {
            row.setAlpha(0f);
            row.setTranslationY(slideOffsetPx);
        }
    }

    public void playEntranceAnimation(boolean animate) {
        cancelAnimations();
        if (!animate) {
            for (View row : rowViews) {
                row.setAlpha(1f);
                row.setTranslationY(0f);
            }
            return;
        }
        for (int i = 0; i < rowViews.size(); i++) {
            rowViews.get(i).animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(45L + i * ROW_STAGGER_MS)
                    .setDuration(ROW_ENTRANCE_MS)
                    .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                    .start();
        }
    }

    public void cancelAnimations() {
        for (View row : rowViews) {
            row.animate().cancel();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimations();
        super.onDetachedFromWindow();
    }
}
