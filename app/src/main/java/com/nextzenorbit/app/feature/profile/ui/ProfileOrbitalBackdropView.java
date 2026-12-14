package com.nextzenorbit.app.feature.profile.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.ThemeManager;

/**
 * Lightweight static Canvas backdrop drawing minimal orbital curved arcs behind the profile
 * photograph, matching the brand aesthetic without continuous animations.
 */
public class ProfileOrbitalBackdropView extends View {

    private final Paint primaryArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint secondaryArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path primaryArcPath = new Path();
    private final Path secondaryArcPath = new Path();

    private final int brandSecondary;
    private final int brandPurple;
    private final boolean isDarkMode;

    public ProfileOrbitalBackdropView(@NonNull Context context) {
        this(context, null);
    }

    public ProfileOrbitalBackdropView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ProfileOrbitalBackdropView(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

        brandSecondary = ContextCompat.getColor(context, R.color.brand_secondary);
        brandPurple = ContextCompat.getColor(context, R.color.brand_purple);
        isDarkMode = ThemeManager.isDarkModeActive(context);

        float strokePx = getResources().getDimension(R.dimen.profile_orbital_stroke_width);
        primaryArcPaint.setStyle(Paint.Style.STROKE);
        primaryArcPaint.setStrokeWidth(strokePx);
        primaryArcPaint.setStrokeCap(Paint.Cap.ROUND);

        secondaryArcPaint.setStyle(Paint.Style.STROKE);
        secondaryArcPaint.setStrokeWidth(strokePx * 0.85f);
        secondaryArcPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) {
            return;
        }

        // Primary convex orbital arc peaking behind the centered profile avatar
        float peakY = h * 0.30f;
        float edgeY = h * 0.62f;
        primaryArcPath.reset();
        primaryArcPath.moveTo(-w * 0.06f, edgeY);
        primaryArcPath.quadTo(w * 0.50f, peakY - (edgeY - peakY) * 0.65f, w * 1.06f, edgeY);

        // Subtle secondary concentric orbital arc slightly lower
        float secondaryPeakY = h * 0.40f;
        float secondaryEdgeY = h * 0.78f;
        secondaryArcPath.reset();
        secondaryArcPath.moveTo(-w * 0.04f, secondaryEdgeY);
        secondaryArcPath.quadTo(
                w * 0.50f,
                secondaryPeakY - (secondaryEdgeY - secondaryPeakY) * 0.58f,
                w * 1.04f,
                secondaryEdgeY
        );

        int primaryPeakAlpha = isDarkMode ? 52 : 34;
        int primaryMidAlpha = isDarkMode ? 32 : 20;
        LinearGradient primaryShader = new LinearGradient(
                0f,
                0f,
                w,
                0f,
                new int[]{
                        Color.TRANSPARENT,
                        withAlpha(brandSecondary, primaryMidAlpha),
                        withAlpha(brandSecondary, primaryPeakAlpha),
                        withAlpha(brandPurple, primaryMidAlpha),
                        Color.TRANSPARENT
                },
                new float[]{0f, 0.22f, 0.50f, 0.78f, 1f},
                Shader.TileMode.CLAMP
        );
        primaryArcPaint.setShader(primaryShader);

        int secondaryAlpha = isDarkMode ? 24 : 16;
        LinearGradient secondaryShader = new LinearGradient(
                0f,
                0f,
                w,
                0f,
                new int[]{
                        Color.TRANSPARENT,
                        withAlpha(brandPurple, secondaryAlpha),
                        Color.TRANSPARENT
                },
                new float[]{0.08f, 0.50f, 0.92f},
                Shader.TileMode.CLAMP
        );
        secondaryArcPaint.setShader(secondaryShader);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        canvas.drawPath(secondaryArcPath, secondaryArcPaint);
        canvas.drawPath(primaryArcPath, primaryArcPaint);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
