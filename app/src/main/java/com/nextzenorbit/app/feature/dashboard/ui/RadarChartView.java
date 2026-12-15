package com.nextzenorbit.app.feature.dashboard.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;

/**
 * Custom 4-axis radar chart drawing concentric diamond grid lines,
 * category data polygon outline/fill, and node markers with non-overlapping labels.
 */
public class RadarChartView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint polygonFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint polygonStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint percentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path diamondPath = new Path();
    private final Path polygonPath = new Path();

    private int technicalScore = 70;
    private int experienceScore = 80;
    private int educationScore = 75;
    private int softSkillsScore = 65;

    public RadarChartView(@NonNull Context context) {
        super(context);
        init();
    }

    public RadarChartView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RadarChartView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1f * density);
        gridPaint.setColor(Color.parseColor("#33FFFFFF"));

        polygonFillPaint.setStyle(Paint.Style.FILL);
        polygonFillPaint.setColor(Color.parseColor("#38FF2869"));

        polygonStrokePaint.setStyle(Paint.Style.STROKE);
        polygonStrokePaint.setStrokeWidth(2f * density);
        polygonStrokePaint.setColor(Color.parseColor("#FF2869"));

        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(Color.parseColor("#FF2869"));

        labelPaint.setTextSize(11f * density);
        labelPaint.setColor(ContextCompat.getColor(getContext(), R.color.home_text_secondary));

        percentPaint.setTextSize(12f * density);
        percentPaint.setFakeBoldText(true);
        percentPaint.setColor(Color.parseColor("#FF2869"));
    }

    public void setScores(int technical, int experience, int education, int softSkills) {
        this.technicalScore = technical;
        this.experienceScore = experience;
        this.educationScore = education;
        this.softSkillsScore = softSkills;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float centerX = width / 2f;
        float centerY = height / 2f + 4f * density;
        float maxRadius = Math.min(width, height) / 2f - 38f * density;

        float[] levels = {0.25f, 0.50f, 0.75f, 1.00f};
        for (float level : levels) {
            float r = maxRadius * level;
            diamondPath.reset();
            diamondPath.moveTo(centerX, centerY - r);
            diamondPath.lineTo(centerX + r, centerY);
            diamondPath.lineTo(centerX, centerY + r);
            diamondPath.lineTo(centerX - r, centerY);
            diamondPath.close();
            canvas.drawPath(diamondPath, gridPaint);
        }

        canvas.drawLine(centerX, centerY - maxRadius, centerX, centerY + maxRadius, gridPaint);
        canvas.drawLine(centerX - maxRadius, centerY, centerX + maxRadius, centerY, gridPaint);

        float topY = centerY - maxRadius * (technicalScore / 100f);
        float rightX = centerX + maxRadius * (experienceScore / 100f);
        float bottomY = centerY + maxRadius * (educationScore / 100f);
        float leftX = centerX - maxRadius * (softSkillsScore / 100f);

        polygonPath.reset();
        polygonPath.moveTo(centerX, topY);
        polygonPath.lineTo(rightX, centerY);
        polygonPath.lineTo(centerX, bottomY);
        polygonPath.lineTo(leftX, centerY);
        polygonPath.close();

        canvas.drawPath(polygonPath, polygonFillPaint);
        canvas.drawPath(polygonPath, polygonStrokePaint);

        float dotRadius = 4f * density;
        canvas.drawCircle(centerX, topY, dotRadius, dotPaint);
        canvas.drawCircle(rightX, centerY, dotRadius, dotPaint);
        canvas.drawCircle(centerX, bottomY, dotRadius, dotPaint);
        canvas.drawCircle(leftX, centerY, dotRadius, dotPaint);

        labelPaint.setTextAlign(Paint.Align.CENTER);
        percentPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Technical", centerX, centerY - maxRadius - 16f * density, labelPaint);
        canvas.drawText(technicalScore + "%", centerX, centerY - maxRadius - 3f * density, percentPaint);

        labelPaint.setTextAlign(Paint.Align.LEFT);
        percentPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("Experience", centerX + maxRadius + 8f * density, centerY - 2f * density, labelPaint);
        canvas.drawText(experienceScore + "%", centerX + maxRadius + 8f * density, centerY + 13f * density, percentPaint);

        labelPaint.setTextAlign(Paint.Align.CENTER);
        percentPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Education", centerX, centerY + maxRadius + 15f * density, labelPaint);
        canvas.drawText(educationScore + "%", centerX, centerY + maxRadius + 28f * density, percentPaint);

        labelPaint.setTextAlign(Paint.Align.RIGHT);
        percentPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Soft Skills", centerX - maxRadius - 8f * density, centerY - 2f * density, labelPaint);
        canvas.drawText(softSkillsScore + "%", centerX - maxRadius - 8f * density, centerY + 13f * density, percentPaint);
    }
}
