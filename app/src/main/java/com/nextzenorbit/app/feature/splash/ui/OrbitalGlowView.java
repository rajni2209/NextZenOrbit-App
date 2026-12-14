package com.nextzenorbit.app.feature.splash.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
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
 * Lightweight hardware-accelerated Canvas View that renders the tilted elliptical orbital path,
 * moving red-to-pink glowing light with a fading trail, and soft ambient glow around the logo.
 * Reuses all drawing objects across frames for smooth 60 FPS performance.
 */
public class OrbitalGlowView extends View {

    private static final float ORBIT_TILT_DEGREES = -30f;
    private static final float BASE_RX_FACTOR = 0.74f;
    private static final float BASE_RY_FACTOR = 0.34f;
    private static final float TRAIL_FRACTION = 0.22f;
    private static final int TRAIL_SEGMENTS = 6;

    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ambientGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint headHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint headCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path baseOrbitPath = new Path();
    private final Path transformedOrbitPath = new Path();
    private final Path trailSegmentPath = new Path();
    private final PathMeasure pathMeasure = new PathMeasure();
    private final Matrix orbitMatrix = new Matrix();
    private final Matrix shaderMatrix = new Matrix();
    private final RectF baseBounds = new RectF();
    private final float[] headPoint = new float[2];

    private final int brandPrimary;
    private final int brandSecondary;
    private final boolean isDarkMode;

    private RadialGradient ambientShader;
    private RadialGradient headHaloShader;

    private float centerX;
    private float centerY;
    private float baseLogoWidth;

    private float ringScale = 0.85f;
    private float orbitProgress = 0f;
    private float ringAlpha = 0f;
    private float lightAlpha = 0f;
    private float ambientGlowAlpha = 0f;

    public OrbitalGlowView(@NonNull Context context) {
        this(context, null);
    }

    public OrbitalGlowView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public OrbitalGlowView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        brandPrimary = ContextCompat.getColor(context, R.color.brand_primary);
        brandSecondary = ContextCompat.getColor(context, R.color.brand_secondary);
        isDarkMode = ThemeManager.isDarkModeActive(context);

        initPaints(context);
        initShaders();
    }

    private void initPaints(@NonNull Context context) {
        float strokeWidth = context.getResources().getDimension(R.dimen.splash_orbital_stroke_width);

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(strokeWidth);
        ringPaint.setColor(brandSecondary);

        trailPaint.setStyle(Paint.Style.STROKE);
        trailPaint.setStrokeCap(Paint.Cap.ROUND);
        trailPaint.setStrokeJoin(Paint.Join.ROUND);

        ambientGlowPaint.setStyle(Paint.Style.FILL);
        headHaloPaint.setStyle(Paint.Style.FILL);

        headCorePaint.setStyle(Paint.Style.FILL);
        headCorePaint.setColor(isDarkMode ? Color.WHITE : brandSecondary);
    }

    private void initShaders() {
        int ambientPeak = isDarkMode
                ? Color.argb(96, Color.red(brandPrimary), Color.green(brandPrimary), Color.blue(brandPrimary))
                : Color.argb(46, Color.red(brandPrimary), Color.green(brandPrimary), Color.blue(brandPrimary));
        int ambientMid = isDarkMode
                ? Color.argb(38, Color.red(brandSecondary), Color.green(brandSecondary), Color.blue(brandSecondary))
                : Color.argb(18, Color.red(brandSecondary), Color.green(brandSecondary), Color.blue(brandSecondary));

        ambientShader = new RadialGradient(
                0f,
                0f,
                1f,
                new int[]{ambientPeak, ambientMid, Color.TRANSPARENT},
                new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP
        );
        ambientGlowPaint.setShader(ambientShader);

        int haloCenter = Color.argb(
                isDarkMode ? 225 : 185,
                Color.red(brandSecondary),
                Color.green(brandSecondary),
                Color.blue(brandSecondary)
        );
        int haloMid = Color.argb(
                isDarkMode ? 90 : 60,
                Color.red(brandPrimary),
                Color.green(brandPrimary),
                Color.blue(brandPrimary)
        );
        headHaloShader = new RadialGradient(
                0f,
                0f,
                1f,
                new int[]{haloCenter, haloMid, Color.TRANSPARENT},
                new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP
        );
        headHaloPaint.setShader(headHaloShader);
    }

    /**
     * Configures the orbital center and base logo width used to size the elliptical orbit.
     */
    public void configureGeometry(float centerX, float centerY, float baseLogoWidth) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.baseLogoWidth = baseLogoWidth;

        float baseRx = baseLogoWidth * BASE_RX_FACTOR;
        float baseRy = baseLogoWidth * BASE_RY_FACTOR;
        baseBounds.set(-baseRx, -baseRy, baseRx, baseRy);

        baseOrbitPath.reset();
        baseOrbitPath.addOval(baseBounds, Path.Direction.CW);
        invalidate();
    }

    public void setRingScale(float ringScale) {
        this.ringScale = ringScale;
        invalidate();
    }

    public void setOrbitProgress(float orbitProgress) {
        this.orbitProgress = orbitProgress;
        invalidate();
    }

    public void setRingAlpha(float ringAlpha) {
        this.ringAlpha = clamp01(ringAlpha);
        invalidate();
    }

    public void setLightAlpha(float lightAlpha) {
        this.lightAlpha = clamp01(lightAlpha);
        invalidate();
    }

    public void setAmbientGlowAlpha(float ambientGlowAlpha) {
        this.ambientGlowAlpha = clamp01(ambientGlowAlpha);
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (baseLogoWidth <= 0f) {
            return;
        }

        // 1. Soft red/pink ambient glow behind the logo
        if (ambientGlowAlpha > 0.005f) {
            float glowRadius = baseLogoWidth * (0.95f + 0.25f * ringScale);
            shaderMatrix.reset();
            shaderMatrix.setScale(glowRadius, glowRadius);
            shaderMatrix.postTranslate(centerX, centerY);
            ambientShader.setLocalMatrix(shaderMatrix);
            ambientGlowPaint.setAlpha(Math.round(255f * ambientGlowAlpha));
            canvas.drawCircle(centerX, centerY, glowRadius, ambientGlowPaint);
        }

        if (ringAlpha <= 0.005f && lightAlpha <= 0.005f) {
            return;
        }

        // Build scaled & -30deg tilted elliptical path without allocations
        orbitMatrix.reset();
        orbitMatrix.setScale(ringScale, ringScale);
        orbitMatrix.postRotate(ORBIT_TILT_DEGREES);
        orbitMatrix.postTranslate(centerX, centerY);
        baseOrbitPath.transform(orbitMatrix, transformedOrbitPath);

        // 2. Thin orbital ring
        if (ringAlpha > 0.005f) {
            float maxRingAlpha = isDarkMode ? 0.42f : 0.30f;
            ringPaint.setAlpha(Math.round(255f * maxRingAlpha * ringAlpha));
            canvas.drawPath(transformedOrbitPath, ringPaint);
        }

        // 3. Moving glowing light + gradually fading trail
        if (lightAlpha > 0.005f) {
            pathMeasure.setPath(transformedOrbitPath, false);
            float pathLen = pathMeasure.getLength();
            if (pathLen <= 0f) {
                return;
            }

            float headDist = (orbitProgress % 1f) * pathLen;
            if (headDist < 0f) {
                headDist += pathLen;
            }
            float totalTrailLen = pathLen * TRAIL_FRACTION;
            float baseStroke = ringPaint.getStrokeWidth();

            for (int i = 0; i < TRAIL_SEGMENTS; i++) {
                float t0 = (float) i / TRAIL_SEGMENTS;
                float t1 = (float) (i + 1) / TRAIL_SEGMENTS;
                float segStart = headDist - totalTrailLen * (1f - t0);
                float segEnd = headDist - totalTrailLen * (1f - t1);

                float fade = t1 * t1; // quadratic fade toward head
                int segColor = blendColor(brandPrimary, brandSecondary, t1);
                trailPaint.setColor(segColor);
                trailPaint.setAlpha(Math.round(235f * fade * lightAlpha));
                trailPaint.setStrokeWidth(baseStroke * (0.75f + 1.15f * t1));

                drawWrappedSegment(canvas, segStart, segEnd, pathLen);
            }

            if (pathMeasure.getPosTan(headDist, headPoint, null)) {
                float haloRadius = baseStroke * 7.5f;
                shaderMatrix.reset();
                shaderMatrix.setScale(haloRadius, haloRadius);
                shaderMatrix.postTranslate(headPoint[0], headPoint[1]);
                headHaloShader.setLocalMatrix(shaderMatrix);
                headHaloPaint.setAlpha(Math.round(255f * lightAlpha));
                canvas.drawCircle(headPoint[0], headPoint[1], haloRadius, headHaloPaint);

                headCorePaint.setAlpha(Math.round(255f * lightAlpha));
                canvas.drawCircle(headPoint[0], headPoint[1], baseStroke * 1.65f, headCorePaint);
            }
        }
    }

    private void drawWrappedSegment(
            @NonNull Canvas canvas,
            float startDist,
            float endDist,
            float pathLen
    ) {
        if (endDist <= 0f) {
            trailSegmentPath.reset();
            pathMeasure.getSegment(pathLen + startDist, pathLen + endDist, trailSegmentPath, true);
            canvas.drawPath(trailSegmentPath, trailPaint);
        } else if (startDist < 0f) {
            trailSegmentPath.reset();
            pathMeasure.getSegment(pathLen + startDist, pathLen, trailSegmentPath, true);
            canvas.drawPath(trailSegmentPath, trailPaint);

            trailSegmentPath.reset();
            pathMeasure.getSegment(0f, endDist, trailSegmentPath, true);
            canvas.drawPath(trailSegmentPath, trailPaint);
        } else {
            trailSegmentPath.reset();
            pathMeasure.getSegment(startDist, endDist, trailSegmentPath, true);
            canvas.drawPath(trailSegmentPath, trailPaint);
        }
    }

    private static int blendColor(int fromColor, int toColor, float ratio) {
        float inv = 1f - ratio;
        int r = Math.round(Color.red(fromColor) * inv + Color.red(toColor) * ratio);
        int g = Math.round(Color.green(fromColor) * inv + Color.green(toColor) * ratio);
        int b = Math.round(Color.blue(fromColor) * inv + Color.blue(toColor) * ratio);
        return Color.rgb(r, g, b);
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
