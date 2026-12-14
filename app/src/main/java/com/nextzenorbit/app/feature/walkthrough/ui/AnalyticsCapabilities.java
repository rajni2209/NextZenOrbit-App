package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentWalkthroughAnalyticsCapabilityRowBinding;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Uncarded list of analytics capability rows with sequential entrance animation.
 */
public class AnalyticsCapabilities extends LinearLayout {

    private static final long ROW_STAGGER_MS = 65L;
    private static final long ROW_ENTRANCE_MS = 220L;

    private final List<View> rowViews = new ArrayList<>();
    private final float slideOffsetPx;

    public AnalyticsCapabilities(@NonNull Context context) {
        this(context, null);
    }

    public AnalyticsCapabilities(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AnalyticsCapabilities(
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
        List<Integer> capabilityResList = WalkthroughConfig.getAnalyticsCapabilities();
        int rowGap = getResources().getDimensionPixelSize(R.dimen.walkthrough_analytics_capability_gap);

        for (int i = 0; i < capabilityResList.size(); i++) {
            ComponentWalkthroughAnalyticsCapabilityRowBinding rowBinding =
                    ComponentWalkthroughAnalyticsCapabilityRowBinding.inflate(inflater, this, false);
            rowBinding.tvAnalyticsCapabilityText.setText(capabilityResList.get(i));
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
                    .setStartDelay(i * ROW_STAGGER_MS)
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
