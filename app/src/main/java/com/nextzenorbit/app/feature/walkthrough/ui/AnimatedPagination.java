package com.nextzenorbit.app.feature.walkthrough.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.Interpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;

/**
 * Custom animated pagination indicator displaying circular grey inactive dots and an elongated
 * pink-gradient active capsule with a subtle glow halo.
 */
public class AnimatedPagination extends View {

    private static final long TRANSITION_DURATION_MS = 300L;

    private final Paint inactivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF dotRect = new RectF();
    private final RectF glowRect = new RectF();
    private final Matrix gradientMatrix = new Matrix();
    private final Interpolator easeInOutInterpolator = new FastOutSlowInInterpolator();

    private final float dotSize;
    private final float activeDotWidth;
    private final float dotGap;
    private final float glowSpread;

    private final int inactiveColor;
    private final int brandPrimary;
    private final int brandSecondary;
    private final int brandPurple;
    private final LinearGradient activeGradient;

    private int pageCount = 0;
    private int targetPage = 0;
    private float animatedPosition = 0f;
    @Nullable
    private ValueAnimator pageAnimator;

    public AnimatedPagination(@NonNull Context context) {
        this(context, null);
    }

    public AnimatedPagination(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AnimatedPagination(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        dotSize = getResources().getDimension(R.dimen.walkthrough_dot_size);
        activeDotWidth = getResources().getDimension(R.dimen.walkthrough_dot_active_width);
        dotGap = getResources().getDimension(R.dimen.walkthrough_dot_gap);
        glowSpread = dotSize * 0.55f;

        inactiveColor = ContextCompat.getColor(context, R.color.walkthrough_dot_inactive);
        brandPrimary = ContextCompat.getColor(context, R.color.brand_primary);
        brandSecondary = ContextCompat.getColor(context, R.color.brand_secondary);
        brandPurple = ContextCompat.getColor(context, R.color.brand_purple);

        inactivePaint.setStyle(Paint.Style.FILL);
        inactivePaint.setColor(inactiveColor);

        activeGradient = new LinearGradient(
                0f,
                0f,
                1f,
                0f,
                new int[]{brandPrimary, brandSecondary, brandPurple},
                null,
                Shader.TileMode.CLAMP
        );
        activePaint.setStyle(Paint.Style.FILL);
        activePaint.setShader(activeGradient);

        glowPaint.setStyle(Paint.Style.FILL);
        glowPaint.setColor(brandSecondary);
    }

    /**
     * Dynamically sets the total number of walkthrough screens represented by pagination dots.
     */
    public void setPageCount(int count) {
        int safeCount = Math.max(0, count);
        if (this.pageCount == safeCount) {
            return;
        }
        this.pageCount = safeCount;
        this.targetPage = clampPage(this.targetPage);
        this.animatedPosition = this.targetPage;
        cancelAnimator();
        updateContentDescription();
        requestLayout();
        invalidate();
    }

    /**
     * Transitions the active pagination capsule to {@code pageIndex}.
     */
    public void setCurrentPage(int pageIndex, boolean animate) {
        int clamped = clampPage(pageIndex);
        this.targetPage = clamped;
        updateContentDescription();
        cancelAnimator();

        if (!animate
                || !UiUtils.areAnimationsEnabled(getContext())
                || Math.abs(animatedPosition - clamped) < 0.001f) {
            animatedPosition = clamped;
            invalidate();
            return;
        }

        pageAnimator = ValueAnimator.ofFloat(animatedPosition, (float) clamped);
        pageAnimator.setDuration(TRANSITION_DURATION_MS);
        pageAnimator.setInterpolator(easeInOutInterpolator);
        pageAnimator.addUpdateListener(animation -> {
            animatedPosition = (float) animation.getAnimatedValue();
            invalidate();
        });
        pageAnimator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (pageCount <= 0) {
            setMeasuredDimension(0, 0);
            return;
        }
        float contentWidth = (pageCount - 1) * dotSize
                + activeDotWidth
                + Math.max(0, pageCount - 1) * dotGap;
        int desiredWidth = Math.round(contentWidth + glowSpread * 2f)
                + getPaddingStart()
                + getPaddingEnd();
        int desiredHeight = Math.round(dotSize + glowSpread * 2f)
                + getPaddingTop()
                + getPaddingBottom();

        setMeasuredDimension(
                resolveSize(desiredWidth, widthMeasureSpec),
                resolveSize(desiredHeight, heightMeasureSpec)
        );
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (pageCount <= 0) {
            return;
        }

        float totalContentWidth = (pageCount - 1) * dotSize
                + activeDotWidth
                + Math.max(0, pageCount - 1) * dotGap;
        float cursorX = (getWidth() - totalContentWidth) / 2f;
        float centerY = getHeight() / 2f;
        float radius = dotSize / 2f;

        for (int i = 0; i < pageCount; i++) {
            float distance = Math.abs(animatedPosition - i);
            float activeWeight = Math.max(0f, 1f - distance);

            float width = dotSize + (activeDotWidth - dotSize) * activeWeight;
            float left = cursorX;
            float top = centerY - radius;
            float right = left + width;
            float bottom = centerY + radius;

            // Subtle layered glow around the active capsule without BlurMaskFilter
            if (activeWeight > 0.02f) {
                float outerPad = glowSpread * activeWeight;
                glowRect.set(left - outerPad, top - outerPad, right + outerPad, bottom + outerPad);
                glowPaint.setAlpha(Math.round(38f * activeWeight));
                canvas.drawRoundRect(glowRect, glowRect.height() / 2f, glowRect.height() / 2f, glowPaint);

                float innerPad = outerPad * 0.5f;
                glowRect.set(left - innerPad, top - innerPad, right + innerPad, bottom + innerPad);
                glowPaint.setAlpha(Math.round(64f * activeWeight));
                canvas.drawRoundRect(glowRect, glowRect.height() / 2f, glowRect.height() / 2f, glowPaint);
            }

            // Draw muted inactive base dot first
            dotRect.set(left, top, right, bottom);
            if (activeWeight < 0.999f) {
                inactivePaint.setColor(blendColor(inactiveColor, brandPrimary, activeWeight));
                inactivePaint.setAlpha(Math.round(Color.alpha(inactiveColor) * (1f - activeWeight * 0.5f)));
                canvas.drawRoundRect(dotRect, radius, radius, inactivePaint);
            }

            // Overlay horizontal pink-to-magenta gradient according to activeWeight
            if (activeWeight > 0.01f) {
                gradientMatrix.reset();
                gradientMatrix.setScale(Math.max(1f, width), 1f);
                gradientMatrix.postTranslate(left, 0f);
                activeGradient.setLocalMatrix(gradientMatrix);
                activePaint.setAlpha(Math.round(255f * activeWeight));
                canvas.drawRoundRect(dotRect, radius, radius, activePaint);
            }

            cursorX += width + dotGap;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimator();
        super.onDetachedFromWindow();
    }

    private int clampPage(int index) {
        if (pageCount <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(pageCount - 1, index));
    }

    private void cancelAnimator() {
        if (pageAnimator != null) {
            pageAnimator.cancel();
            pageAnimator = null;
        }
    }

    private void updateContentDescription() {
        if (pageCount > 0) {
            setContentDescription(getContext().getString(
                    R.string.cd_walkthrough_pagination,
                    targetPage + 1,
                    pageCount
            ));
        }
    }

    private static int blendColor(int fromColor, int toColor, float ratio) {
        float inv = 1f - ratio;
        int a = Math.round(Color.alpha(fromColor) * inv + Color.alpha(toColor) * ratio);
        int r = Math.round(Color.red(fromColor) * inv + Color.red(toColor) * ratio);
        int g = Math.round(Color.green(fromColor) * inv + Color.green(toColor) * ratio);
        int b = Math.round(Color.blue(fromColor) * inv + Color.blue(toColor) * ratio);
        return Color.argb(a, r, g, b);
    }
}
