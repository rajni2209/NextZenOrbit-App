package com.nextzenorbit.app.feature.profile.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;

/**
 * Draws the smooth red-to-pink gradient outer ring around the centered profile photograph.
 */
public class ProfileAvatarRingView extends View {

    private static final int SOFT_PINK_HIGHLIGHT = 0xFFFF86B4;

    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float strokeWidthPx;
    private final int brandPrimary;
    private final int brandSecondary;
    private final int brandPurple;

    public ProfileAvatarRingView(@NonNull Context context) {
        this(context, null);
    }

    public ProfileAvatarRingView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ProfileAvatarRingView(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

        strokeWidthPx = getResources().getDimension(R.dimen.profile_avatar_ring_stroke);
        brandPrimary = ContextCompat.getColor(context, R.color.brand_primary);
        brandSecondary = ContextCompat.getColor(context, R.color.brand_secondary);
        brandPurple = ContextCompat.getColor(context, R.color.brand_purple);

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(strokeWidthPx);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) {
            return;
        }
        LinearGradient shader = new LinearGradient(
                0f,
                h,
                w,
                0f,
                new int[]{SOFT_PINK_HIGHLIGHT, brandSecondary, brandPrimary, brandPurple},
                new float[]{0f, 0.42f, 0.72f, 1f},
                Shader.TileMode.CLAMP
        );
        ringPaint.setShader(shader);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float halfSize = Math.min(getWidth(), getHeight()) * 0.5f;
        float radius = halfSize - (strokeWidthPx * 0.5f);
        if (radius > 0f) {
            canvas.drawCircle(getWidth() * 0.5f, getHeight() * 0.5f, radius, ringPaint);
        }
    }
}
