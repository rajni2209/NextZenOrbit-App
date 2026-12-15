package com.nextzenorbit.app.feature.dashboard.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;

/**
 * Custom circular progress indicator rendering the score percentage in the center
 * with an amber progress arc and a neutral track.
 */
public class CircularScoreView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scoreTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subtitleTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF ovalRect = new RectF();

    private int score = 72;

    public CircularScoreView(@NonNull Context context) {
        super(context);
        init();
    }

    public CircularScoreView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CircularScoreView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(7f * density);
        trackPaint.setColor(Color.parseColor("#29FFFFFF"));

        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(7f * density);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setColor(Color.parseColor("#FFB000"));

        scoreTextPaint.setTextAlign(Paint.Align.CENTER);
        scoreTextPaint.setTextSize(22f * density);
        scoreTextPaint.setFakeBoldText(true);
        scoreTextPaint.setColor(ContextCompat.getColor(getContext(), R.color.home_text_primary));

        subtitleTextPaint.setTextAlign(Paint.Align.CENTER);
        subtitleTextPaint.setTextSize(10.5f * density);
        subtitleTextPaint.setColor(ContextCompat.getColor(getContext(), R.color.home_text_secondary));
    }

    public void setScore(int score) {
        this.score = score;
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

        float strokeWidth = progressPaint.getStrokeWidth();
        float padding = strokeWidth / 2f + 2f;
        ovalRect.set(padding, padding, width - padding, height - padding);

        canvas.drawArc(ovalRect, 0f, 360f, false, trackPaint);

        float sweepAngle = 360f * (score / 100f);
        canvas.drawArc(ovalRect, -90f, sweepAngle, false, progressPaint);

        float centerX = width / 2f;
        float centerY = height / 2f;

        String scoreText = score + "%";
        canvas.drawText(scoreText, centerX, centerY - 2f, scoreTextPaint);

        String subtitle = "Match Score";
        canvas.drawText(subtitle, centerX, centerY + 14f * getResources().getDisplayMetrics().density, subtitleTextPaint);
    }
}
