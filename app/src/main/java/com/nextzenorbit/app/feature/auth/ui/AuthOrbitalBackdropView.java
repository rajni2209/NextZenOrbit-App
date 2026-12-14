package com.nextzenorbit.app.feature.auth.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.ThemeManager;

/**
 * Lightweight static Canvas backdrop drawing the subtle tilted elliptical orbital outline and
 * soft red accent glow point behind the authentication card without continuous frame animations.
 */
public class AuthOrbitalBackdropView extends View {

    private static final float PRIMARY_TILT_DEGREES = -24f;
    private static final float SECONDARY_TILT_DEGREES = 16f;
    private static final float ACCENT_DOT_PATH_FRACTION = 0.87f;

    private final Paint primaryOrbitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint secondaryOrbitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path baseOrbitPath = new Path();
    private final Path primaryOrbitPath = new Path();
    private final Path secondaryOrbitPath = new Path();
    private final PathMeasure pathMeasure = new PathMeasure();
    private final Matrix transformMatrix = new Matrix();
    private final Matrix shaderMatrix = new Matrix();
    private final RectF ovalBounds = new RectF();
    private final float[] accentPoint = new float[2];

    private final int brandPrimary;
    private final int brandPurple;
    private final int brandSecondary;
    private final boolean isDarkMode;
    private final float dotCoreRadiusPx;
    private final float dotHaloRadiusPx;

    private RadialGradient dotGlowShader;
    private boolean hasAccentPoint = false;

    public AuthOrbitalBackdropView(@NonNull Context context) {
        this(context, null);
    }

    public AuthOrbitalBackdropView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AuthOrbitalBackdropView(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

        brandPrimary = ContextCompat.getColor(context, R.color.brand_primary);
        brandSecondary = ContextCompat.getColor(context, R.color.brand_secondary);
        brandPurple = ContextCompat.getColor(context, R.color.brand_purple);
        isDarkMode = ThemeManager.isDarkModeActive(context);
        float strokeWidthPx = getResources().getDimension(R.dimen.auth_orbital_stroke_width);
        dotCoreRadiusPx = strokeWidthPx * 2.8f;
        dotHaloRadiusPx = strokeWidthPx * 14f;

        primaryOrbitPaint.setStyle(Paint.Style.STROKE);
        primaryOrbitPaint.setStrokeWidth(strokeWidthPx);

        secondaryOrbitPaint.setStyle(Paint.Style.STROKE);
        secondaryOrbitPaint.setStrokeWidth(strokeWidthPx * 0.85f);

        dotGlowPaint.setStyle(Paint.Style.FILL);
        dotCorePaint.setStyle(Paint.Style.FILL);
        dotCorePaint.setColor(brandSecondary);
        dotCorePaint.setAlpha(isDarkMode ? 235 : 210);

        initDotShader();
    }

    private void initDotShader() {
        int glowCenter = withAlpha(brandPrimary, isDarkMode ? 140 : 105);
        int glowMid = withAlpha(brandSecondary, isDarkMode ? 55 : 38);
        dotGlowShader = new RadialGradient(
                0f,
                0f,
                1f,
                new int[]{glowCenter, glowMid, Color.TRANSPARENT},
                new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP
        );
        dotGlowPaint.setShader(dotGlowShader);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) {
            hasAccentPoint = false;
            return;
        }

        float centerX = w * 0.5f;
        float centerY = h * 0.48f;
        float radiusX = Math.min(w * 0.64f, h * 0.42f);
        float radiusY = radiusX * 0.54f;

        ovalBounds.set(-radiusX, -radiusY, radiusX, radiusY);
        baseOrbitPath.reset();
        baseOrbitPath.addOval(ovalBounds, Path.Direction.CW);

        transformMatrix.reset();
        transformMatrix.setRotate(PRIMARY_TILT_DEGREES);
        transformMatrix.postTranslate(centerX, centerY);
        baseOrbitPath.transform(transformMatrix, primaryOrbitPath);

        transformMatrix.reset();
        transformMatrix.setScale(0.84f, 0.84f);
        transformMatrix.postRotate(SECONDARY_TILT_DEGREES);
        transformMatrix.postTranslate(centerX, centerY);
        baseOrbitPath.transform(transformMatrix, secondaryOrbitPath);

        int strokeAlpha = isDarkMode ? 78 : 56;
        int secondaryAlpha = isDarkMode ? 36 : 26;
        LinearGradient primaryShader = new LinearGradient(
                centerX - radiusX,
                centerY - radiusY,
                centerX + radiusX,
                centerY + radiusY,
                new int[]{withAlpha(brandPrimary, strokeAlpha), withAlpha(brandPurple, strokeAlpha)},
                null,
                Shader.TileMode.CLAMP
        );
        primaryOrbitPaint.setShader(primaryShader);
        secondaryOrbitPaint.setColor(withAlpha(brandPurple, secondaryAlpha));

        pathMeasure.setPath(primaryOrbitPath, false);
        float len = pathMeasure.getLength();
        hasAccentPoint = len > 0f && pathMeasure.getPosTan(len * ACCENT_DOT_PATH_FRACTION, accentPoint, null);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        canvas.drawPath(secondaryOrbitPath, secondaryOrbitPaint);
        canvas.drawPath(primaryOrbitPath, primaryOrbitPaint);

        if (hasAccentPoint) {
            shaderMatrix.reset();
            shaderMatrix.setScale(dotHaloRadiusPx, dotHaloRadiusPx);
            shaderMatrix.postTranslate(accentPoint[0], accentPoint[1]);
            dotGlowShader.setLocalMatrix(shaderMatrix);
            canvas.drawCircle(accentPoint[0], accentPoint[1], dotHaloRadiusPx, dotGlowPaint);
            canvas.drawCircle(accentPoint[0], accentPoint[1], dotCoreRadiusPx, dotCorePaint);
        }
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
