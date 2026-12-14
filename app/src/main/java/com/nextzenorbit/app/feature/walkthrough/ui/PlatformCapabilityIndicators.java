package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.databinding.ComponentWalkthroughCapabilityItemBinding;
import com.nextzenorbit.app.feature.walkthrough.model.CapabilityIndicatorItem;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;

/**
 * Responsive wrapping strip displaying compact coloured capability dots and labels without
 * causing horizontal overflow on narrower screens.
 */
public class PlatformCapabilityIndicators extends ViewGroup {

    private final int horizontalGap;
    private final int verticalGap;

    public PlatformCapabilityIndicators(@NonNull Context context) {
        this(context, null);
    }

    public PlatformCapabilityIndicators(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PlatformCapabilityIndicators(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        horizontalGap = getResources().getDimensionPixelSize(R.dimen.walkthrough_capability_gap_h);
        verticalGap = getResources().getDimensionPixelSize(R.dimen.walkthrough_capability_gap_v);
        populateIndicators();
    }

    private void populateIndicators() {
        removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(getContext());
        for (CapabilityIndicatorItem item : WalkthroughConfig.getCapabilityIndicators()) {
            ComponentWalkthroughCapabilityItemBinding itemBinding =
                    ComponentWalkthroughCapabilityItemBinding.inflate(inflater, this, false);
            int dotColor = ContextCompat.getColor(getContext(), item.getDotColorRes());
            ViewCompat.setBackgroundTintList(
                    itemBinding.viewCapabilityDot,
                    ColorStateList.valueOf(dotColor)
            );
            itemBinding.tvCapabilityLabel.setText(item.getLabelRes());
            addView(itemBinding.getRoot());
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int maxWidth = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED
                ? Integer.MAX_VALUE
                : Math.max(0, MeasureSpec.getSize(widthMeasureSpec) - getPaddingStart() - getPaddingEnd());

        int currentLineWidth = 0;
        int currentLineHeight = 0;
        int totalWidth = 0;
        int totalHeight = 0;

        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) {
                continue;
            }
            measureChild(child, widthMeasureSpec, heightMeasureSpec);
            int childW = child.getMeasuredWidth();
            int childH = child.getMeasuredHeight();

            int neededW = currentLineWidth == 0 ? childW : currentLineWidth + horizontalGap + childW;
            if (neededW > maxWidth && currentLineWidth > 0) {
                totalWidth = Math.max(totalWidth, currentLineWidth);
                totalHeight += currentLineHeight + verticalGap;
                currentLineWidth = childW;
                currentLineHeight = childH;
            } else {
                currentLineWidth = neededW;
                currentLineHeight = Math.max(currentLineHeight, childH);
            }
        }
        totalWidth = Math.max(totalWidth, currentLineWidth);
        totalHeight += currentLineHeight;

        setMeasuredDimension(
                resolveSize(totalWidth + getPaddingStart() + getPaddingEnd(), widthMeasureSpec),
                resolveSize(totalHeight + getPaddingTop() + getPaddingBottom(), heightMeasureSpec)
        );
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int widthLimit = Math.max(0, right - left - getPaddingEnd());
        int x = getPaddingStart();
        int y = getPaddingTop();
        int lineHeight = 0;

        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            if (child.getVisibility() == GONE) {
                continue;
            }
            int childW = child.getMeasuredWidth();
            int childH = child.getMeasuredHeight();

            if (x > getPaddingStart() && x + childW > widthLimit) {
                x = getPaddingStart();
                y += lineHeight + verticalGap;
                lineHeight = 0;
            }
            child.layout(x, y, x + childW, y + childH);
            x += childW + horizontalGap;
            lineHeight = Math.max(lineHeight, childH);
        }
    }
}
