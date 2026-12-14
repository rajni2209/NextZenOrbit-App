package com.nextzenorbit.app.feature.walkthrough.ui;

import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.UpdateAppearance;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;

/**
 * Shared utility for applying the brand pink-to-magenta horizontal gradient to a target substring
 * inside a multi-line {@link TextView} without breaking line wrapping.
 */
public final class GradientTextHelper {

    private GradientTextHelper() {
        // Utility holder
    }

    @NonNull
    public static View.OnLayoutChangeListener applyHighlightGradient(
            @NonNull TextView headingView,
            @StringRes int fullTextRes,
            @StringRes int highlightTextRes
    ) {
        final String fullText = headingView.getContext().getString(fullTextRes);
        final String highlight = headingView.getContext().getString(highlightTextRes);
        final int startIndex = fullText.indexOf(highlight);
        if (startIndex < 0) {
            headingView.setText(fullText);
            return (v, l, t, r, b, ol, ot, or, ob) -> { };
        }
        final int endIndex = startIndex + highlight.length();
        final int[] gradientColors = new int[]{
                ContextCompat.getColor(headingView.getContext(), R.color.brand_primary),
                ContextCompat.getColor(headingView.getContext(), R.color.brand_secondary),
                ContextCompat.getColor(headingView.getContext(), R.color.brand_purple)
        };

        final HorizontalGradientSpan gradientSpan = new HorizontalGradientSpan(gradientColors);
        final SpannableString spannable = new SpannableString(fullText);
        spannable.setSpan(gradientSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        headingView.setText(spannable);

        final View.OnLayoutChangeListener listener = (v, left, top, right, bottom,
                                                      oldLeft, oldTop, oldRight, oldBottom) ->
                updateBounds(headingView, gradientSpan, startIndex, endIndex);
        headingView.addOnLayoutChangeListener(listener);
        headingView.post(() -> updateBounds(headingView, gradientSpan, startIndex, endIndex));
        return listener;
    }

    private static void updateBounds(
            @NonNull TextView headingView,
            @NonNull HorizontalGradientSpan gradientSpan,
            int startIndex,
            int endIndex
    ) {
        Layout layout = headingView.getLayout();
        if (layout == null) {
            return;
        }
        int startLine = layout.getLineForOffset(startIndex);
        int endLine = layout.getLineForOffset(Math.max(startIndex, endIndex - 1));
        float startX;
        float endX;
        if (startLine == endLine) {
            startX = layout.getPrimaryHorizontal(startIndex);
            endX = layout.getPrimaryHorizontal(endIndex);
        } else {
            startX = 0f;
            endX = Math.max(
                    1f,
                    headingView.getWidth() - headingView.getPaddingLeft() - headingView.getPaddingRight()
            );
        }
        if (endX <= startX) {
            endX = startX + 1f;
        }
        gradientSpan.setGradientBounds(startX, endX);
        headingView.invalidate();
    }

    private static final class HorizontalGradientSpan extends CharacterStyle implements UpdateAppearance {

        private final int[] colors;
        private float startX = 0f;
        private float endX = 1f;
        @Nullable
        private LinearGradient shader;

        HorizontalGradientSpan(@NonNull int[] colors) {
            this.colors = colors;
        }

        void setGradientBounds(float startX, float endX) {
            if (Float.compare(this.startX, startX) != 0 || Float.compare(this.endX, endX) != 0) {
                this.startX = startX;
                this.endX = endX;
                this.shader = new LinearGradient(
                        startX,
                        0f,
                        endX,
                        0f,
                        colors,
                        null,
                        Shader.TileMode.CLAMP
                );
            }
        }

        @Override
        public void updateDrawState(@NonNull TextPaint tp) {
            if (shader != null) {
                tp.setShader(shader);
            } else {
                tp.setColor(colors[0]);
            }
        }
    }
}
