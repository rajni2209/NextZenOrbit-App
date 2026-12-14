package com.nextzenorbit.app.feature.walkthrough.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;

/**
 * Hardware-friendly animated horizontal progress bar with dark track, pink-to-magenta
 * gradient fill, and subtle ambient glow.
 */
public class AnimatedProgressBar extends View {

    private static final long PROGRESS_ANIM_DURATION_MS = 900L;

    /**
     * Optional listener receiving interpolated integer progress updates for paired percentage text.
     */
    public interface ProgressUpdateListener {
        void onProgressUpdated(int percent);
    }

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final RectF fillRect = new RectF();
    private final RectF glowRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();

    private final float barHeight;
    private final float glowPad;
    private final LinearGradient fillGradient;

    private float animatedFraction = 0f;
    @Nullable
    private ValueAnimator progressAnimator;
    @Nullable
    private ProgressUpdateListener progressUpdateListener;

    public AnimatedProgressBar(@NonNull Context context) {
        this(context, null);
    }

    public AnimatedProgressBar(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AnimatedProgressBar(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        barHeight = getResources().getDimension(R.dimen.walkthrough_progress_bar_height);
        glowPad = barHeight * 0.45f;

        trackPaint.setStyle(Paint.Style.FILL);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.walkthrough_progress_track));

        glowPaint.setStyle(Paint.Style.FILL);
        glowPaint.setColor(ContextCompat.getColor(context, R.color.brand_secondary));

        int brandPrimary = ContextCompat.getColor(context, R.color.brand_primary);
        int brandSecondary = ContextCompat.getColor(context, R.color.brand_secondary);
        int brandPurple = ContextCompat.getColor(context, R.color.brand_purple);
        fillGradient = new LinearGradient(
                0f,
                0f,
                1f,
                0f,
                new int[]{brandPrimary, brandSecondary, brandPurple},
                null,
                Shader.TileMode.CLAMP
        );
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setShader(fillGradient);
    }

    public void setProgressUpdateListener(@Nullable ProgressUpdateListener listener) {
        this.progressUpdateListener = listener;
    }

    /**
     * Resets the bar back to 0% before animating forward.
     */
    public void resetToZero() {
        cancelAnimator();
        animatedFraction = 0f;
        notifyProgress(0);
        invalidate();
    }

    /**
     * Animates fill from 0% to {@code targetPercent} (0–100) using an 800–1000ms ease-out curve.
     */
    public void animateToPercent(int targetPercent, boolean animate) {
        int clampedPercent = Math.max(0, Math.min(100, targetPercent));
        float targetFraction = clampedPercent / 100f;
        cancelAnimator();

        if (!animate) {
            animatedFraction = targetFraction;
            notifyProgress(clampedPercent);
            invalidate();
            return;
        }

        animatedFraction = 0f;
        notifyProgress(0);
        invalidate();

        progressAnimator = ValueAnimator.ofFloat(0f, targetFraction);
        progressAnimator.setDuration(PROGRESS_ANIM_DURATION_MS);
        progressAnimator.setInterpolator(UiUtils.DECELERATE_INTERPOLATOR);
        progressAnimator.addUpdateListener(animation -> {
            animatedFraction = (float) animation.getAnimatedValue();
            notifyProgress(Math.round(animatedFraction * 100f));
            invalidate();
        });
        progressAnimator.start();
    }

    private void notifyProgress(int percent) {
        if (progressUpdateListener != null) {
            progressUpdateListener.onProgressUpdated(percent);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredHeight = Math.round(barHeight + glowPad * 2f) + getPaddingTop() + getPaddingBottom();
        setMeasuredDimension(
                resolveSize(getSuggestedMinimumWidth(), widthMeasureSpec),
                resolveSize(desiredHeight, heightMeasureSpec)
        );
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float left = getPaddingStart();
        float right = getWidth() - getPaddingEnd();
        float trackWidth = Math.max(0f, right - left);
        if (trackWidth <= 0f) {
            return;
        }

        float top = (getHeight() - barHeight) / 2f;
        float bottom = top + barHeight;
        float radius = barHeight / 2f;

        trackRect.set(left, top, right, bottom);
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        float fillWidth = trackWidth * Math.max(0f, Math.min(1f, animatedFraction));
        if (fillWidth <= 1f) {
            return;
        }

        float fillRight = Math.max(left + barHeight, left + fillWidth);
        fillRight = Math.min(right, fillRight);

        // Subtle soft glow under filled segment without heavy neon or BlurMaskFilter
        glowRect.set(left - glowPad * 0.4f, top - glowPad, fillRight + glowPad * 0.4f, bottom + glowPad);
        glowPaint.setAlpha(46);
        canvas.drawRoundRect(glowRect, glowRect.height() / 2f, glowRect.height() / 2f, glowPaint);

        fillRect.set(left, top, fillRight, bottom);
        shaderMatrix.reset();
        shaderMatrix.setScale(Math.max(1f, fillRight - left), 1f);
        shaderMatrix.postTranslate(left, 0f);
        fillGradient.setLocalMatrix(shaderMatrix);
        canvas.drawRoundRect(fillRect, radius, radius, fillPaint);
    }

    private void cancelAnimator() {
        if (progressAnimator != null) {
            progressAnimator.cancel();
            progressAnimator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimator();
        super.onDetachedFromWindow();
    }
}
