package com.nextzenorbit.app.feature.walkthrough.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;

/**
 * Custom Canvas-based curved momentum line chart with faint dashed grid lines,
 * bright-pink to cyan horizontal stroke gradient, soft glow, gradient area fill,
 * and left-to-right progressive draw animation revealing a cyan endpoint marker.
 */
public class AnimatedMomentumChart extends View {

    private static final long DRAW_DURATION_MS = 1350L;
    private static final int GRID_LINE_COUNT = 3;

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lineGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint areaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path fullCurvePath = new Path();
    private final Path drawnCurvePath = new Path();
    private final Path filledAreaPath = new Path();
    private final Path gridLinePath = new Path();
    private final PathMeasure pathMeasure = new PathMeasure();
    private final float[] endPosition = new float[2];

    private final float[] normalizedPoints = WalkthroughConfig.getMomentumChartPoints();
    private final float lineWidth;
    private final float markerRadius;
    private final float horizontalInset;
    private final float verticalInset;

    private final int brandPrimary;
    private final int brandSecondary;
    private final int brandPurple;
    private final int brandCyan;
    private final int areaTopColor;
    private final int areaBottomColor;

    private float pathLength = 0f;
    private float endPointX = 0f;
    private float endPointY = 0f;
    private float drawFraction = 0f;

    @Nullable
    private ValueAnimator drawAnimator;

    public AnimatedMomentumChart(@NonNull Context context) {
        this(context, null);
    }

    public AnimatedMomentumChart(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AnimatedMomentumChart(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        lineWidth = getResources().getDimension(R.dimen.walkthrough_chart_line_width);
        markerRadius = getResources().getDimension(R.dimen.walkthrough_chart_marker_radius);
        horizontalInset = markerRadius * 2.2f;
        verticalInset = markerRadius * 2.4f;

        brandPrimary = ContextCompat.getColor(context, R.color.brand_primary);
        brandSecondary = ContextCompat.getColor(context, R.color.brand_secondary);
        brandPurple = ContextCompat.getColor(context, R.color.brand_purple);
        brandCyan = ContextCompat.getColor(context, R.color.brand_cyan);
        areaTopColor = ContextCompat.getColor(context, R.color.walkthrough_chart_area_top);
        areaBottomColor = ContextCompat.getColor(context, R.color.walkthrough_chart_area_bottom);

        float dashUnit = lineWidth * 1.6f;
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(Math.max(1f, lineWidth * 0.35f));
        gridPaint.setColor(ContextCompat.getColor(context, R.color.walkthrough_chart_grid_line));
        gridPaint.setPathEffect(new DashPathEffect(new float[]{dashUnit, dashUnit * 1.4f}, 0f));

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(lineWidth);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        lineGlowPaint.setStyle(Paint.Style.STROKE);
        lineGlowPaint.setStrokeWidth(lineWidth * 2.8f);
        lineGlowPaint.setStrokeCap(Paint.Cap.ROUND);
        lineGlowPaint.setStrokeJoin(Paint.Join.ROUND);
        lineGlowPaint.setAlpha(60);

        areaPaint.setStyle(Paint.Style.FILL);

        markerHaloPaint.setStyle(Paint.Style.FILL);
        markerHaloPaint.setColor(Color.argb(
                90,
                Color.red(brandCyan),
                Color.green(brandCyan),
                Color.blue(brandCyan)
        ));

        markerCorePaint.setStyle(Paint.Style.FILL);
        markerCorePaint.setColor(brandCyan);
    }

    public void resetHidden() {
        cancelAnimation();
        drawFraction = 0f;
        invalidate();
    }

    /**
     * Progressively draws the momentum curve from left to right and reveals the cyan endpoint.
     */
    public void animateDraw(boolean animate) {
        cancelAnimation();
        if (!animate) {
            drawFraction = 1f;
            invalidate();
            return;
        }

        drawFraction = 0f;
        invalidate();

        drawAnimator = ValueAnimator.ofFloat(0f, 1f);
        drawAnimator.setDuration(DRAW_DURATION_MS);
        drawAnimator.setInterpolator(UiUtils.DECELERATE_INTERPOLATOR);
        drawAnimator.addUpdateListener(animation -> {
            drawFraction = (float) animation.getAnimatedValue();
            invalidate();
        });
        drawAnimator.start();
    }

    public void cancelAnimation() {
        if (drawAnimator != null) {
            drawAnimator.cancel();
            drawAnimator = null;
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        rebuildChartGeometry(w, h);
    }

    private void rebuildChartGeometry(int width, int height) {
        if (width <= 0 || height <= 0 || normalizedPoints.length < 2) {
            pathLength = 0f;
            return;
        }

        float left = getPaddingStart() + horizontalInset;
        float right = width - getPaddingEnd() - horizontalInset;
        float top = getPaddingTop() + verticalInset;
        float bottom = height - getPaddingBottom() - verticalInset;
        float chartW = Math.max(1f, right - left);
        float chartH = Math.max(1f, bottom - top);

        int count = normalizedPoints.length;
        float[] px = new float[count];
        float[] py = new float[count];
        for (int i = 0; i < count; i++) {
            float tx = (float) i / (count - 1);
            px[i] = left + chartW * tx;
            py[i] = bottom - chartH * normalizedPoints[i];
        }

        // Smooth Catmull-Rom-inspired cubic Bezier curve preserving week extrema cleanly
        fullCurvePath.reset();
        fullCurvePath.moveTo(px[0], py[0]);
        for (int i = 0; i < count - 1; i++) {
            float prevX = px[Math.max(0, i - 1)];
            float prevY = py[Math.max(0, i - 1)];
            float nextX = px[Math.min(count - 1, i + 2)];
            float nextY = py[Math.min(count - 1, i + 2)];

            float ctrl1X = px[i] + (px[i + 1] - prevX) / 5.5f;
            float ctrl1Y = py[i] + (py[i + 1] - prevY) / 5.5f;
            float ctrl2X = px[i + 1] - (nextX - px[i]) / 5.5f;
            float ctrl2Y = py[i + 1] - (nextY - py[i]) / 5.5f;
            fullCurvePath.cubicTo(ctrl1X, ctrl1Y, ctrl2X, ctrl2Y, px[i + 1], py[i + 1]);
        }

        filledAreaPath.reset();
        filledAreaPath.addPath(fullCurvePath);
        filledAreaPath.lineTo(px[count - 1], bottom);
        filledAreaPath.lineTo(px[0], bottom);
        filledAreaPath.close();

        endPointX = px[count - 1];
        endPointY = py[count - 1];

        pathMeasure.setPath(fullCurvePath, false);
        pathLength = pathMeasure.getLength();

        int[] lineColors = new int[]{brandPrimary, brandSecondary, brandPurple, brandCyan};
        float[] colorStops = new float[]{0f, 0.38f, 0.72f, 1f};
        LinearGradient lineShader = new LinearGradient(
                left,
                0f,
                right,
                0f,
                lineColors,
                colorStops,
                Shader.TileMode.CLAMP
        );
        linePaint.setShader(lineShader);

        LinearGradient glowShader = new LinearGradient(
                left,
                0f,
                right,
                0f,
                new int[]{
                        withAlpha(brandPrimary, 55),
                        withAlpha(brandSecondary, 60),
                        withAlpha(brandPurple, 55),
                        withAlpha(brandCyan, 65)
                },
                colorStops,
                Shader.TileMode.CLAMP
        );
        lineGlowPaint.setShader(glowShader);

        LinearGradient areaShader = new LinearGradient(
                0f,
                top,
                0f,
                bottom,
                areaTopColor,
                areaBottomColor,
                Shader.TileMode.CLAMP
        );
        areaPaint.setShader(areaShader);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (pathLength <= 0f) {
            return;
        }

        float left = getPaddingStart() + horizontalInset * 0.4f;
        float right = getWidth() - getPaddingEnd() - horizontalInset * 0.4f;
        float top = getPaddingTop() + verticalInset;
        float bottom = getHeight() - getPaddingBottom() - verticalInset;
        float chartH = Math.max(1f, bottom - top);

        // 1. Faint horizontal dashed grid lines
        for (int i = 0; i < GRID_LINE_COUNT; i++) {
            float y = top + chartH * (0.20f + 0.30f * i);
            gridLinePath.reset();
            gridLinePath.moveTo(left, y);
            gridLinePath.lineTo(right, y);
            canvas.drawPath(gridLinePath, gridPaint);
        }

        if (drawFraction <= 0.005f) {
            return;
        }

        // 2. Drawn curve segment
        float drawDist = pathLength * Math.max(0f, Math.min(1f, drawFraction));
        drawnCurvePath.reset();
        pathMeasure.getSegment(0f, drawDist, drawnCurvePath, true);

        // 3. Gradient-filled area beneath the drawn portion of the curve
        float currentEndX = endPointX;
        if (drawFraction < 0.999f && pathMeasure.getPosTan(drawDist, endPosition, null)) {
            currentEndX = endPosition[0];
        }
        int saveCount = canvas.save();
        canvas.clipRect(0f, 0f, currentEndX, getHeight());
        areaPaint.setAlpha(Math.round(255f * Math.min(1f, drawFraction * 1.15f)));
        canvas.drawPath(filledAreaPath, areaPaint);
        canvas.restoreToCount(saveCount);

        // 4. Soft glow + continuous gradient curve
        canvas.drawPath(drawnCurvePath, lineGlowPaint);
        canvas.drawPath(drawnCurvePath, linePaint);

        // 5. Cyan endpoint marker appearing as curve finishes drawing
        if (drawFraction > 0.88f) {
            float markerAlpha = Math.min(1f, (drawFraction - 0.88f) / 0.12f);
            float scale = 0.65f + 0.35f * markerAlpha;
            markerHaloPaint.setAlpha(Math.round(90f * markerAlpha));
            markerCorePaint.setAlpha(Math.round(255f * markerAlpha));
            canvas.drawCircle(endPointX, endPointY, markerRadius * 2.1f * scale, markerHaloPaint);
            canvas.drawCircle(endPointX, endPointY, markerRadius * scale, markerCorePaint);
        }
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimation();
        super.onDetachedFromWindow();
    }
}
