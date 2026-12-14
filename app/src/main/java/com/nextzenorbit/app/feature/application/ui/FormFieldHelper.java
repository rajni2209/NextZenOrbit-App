package com.nextzenorbit.app.feature.application.ui;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.Layout;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.snackbar.Snackbar;
import com.nextzenorbit.app.R;

/**
 * Shared UI helpers for form field labels, dropdown display state, custom checkboxes,
 * external legal links, keyboard dismissal, and scroll focus handling.
 */
public final class FormFieldHelper {

    private static final long FOCUS_SCROLL_DELAY_MS = 180L;
    private static final long CHECKBOX_ANIM_MS = 150L;

    public interface CheckedStateProvider {
        boolean isChecked();
    }

    private FormFieldHelper() {
        // Utility class
    }

    /**
     * Renders a required field label with a red accent asterisk suffix.
     */
    public static void setRequiredLabel(
            @NonNull TextView labelView,
            @StringRes int labelRes
    ) {
        Context context = labelView.getContext();
        String base = context.getString(labelRes);
        String suffix = " *";
        SpannableStringBuilder builder = new SpannableStringBuilder(base + suffix);
        int accentColor = ContextCompat.getColor(context, R.color.brand_primary);
        builder.setSpan(
                new ForegroundColorSpan(accentColor),
                base.length(),
                builder.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        labelView.setText(builder);
    }

    /**
     * Renders an optional field label with a muted secondary "(optional)" suffix.
     */
    public static void setOptionalLabel(
            @NonNull TextView labelView,
            @StringRes int labelRes
    ) {
        setOptionalLabelWithDetail(labelView, labelRes, R.string.app_label_optional_suffix);
    }

    /**
     * Renders a field label with a muted secondary detail suffix (e.g. "(optional, select all that apply)").
     */
    public static void setOptionalLabelWithDetail(
            @NonNull TextView labelView,
            @StringRes int labelRes,
            @StringRes int suffixRes
    ) {
        Context context = labelView.getContext();
        String base = context.getString(labelRes);
        String suffix = " " + context.getString(suffixRes);
        SpannableStringBuilder builder = new SpannableStringBuilder(base + suffix);
        int mutedColor = ContextCompat.getColor(context, R.color.home_text_secondary);
        builder.setSpan(
                new ForegroundColorSpan(mutedColor),
                base.length(),
                builder.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        builder.setSpan(
                new StyleSpan(Typeface.NORMAL),
                base.length(),
                builder.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        labelView.setText(builder);
    }

    /**
     * Updates a dropdown/date display TextView between placeholder and selected states.
     */
    public static void applySelectionDisplay(
            @NonNull TextView valueView,
            @Nullable String selectedValue,
            @StringRes int placeholderRes
    ) {
        Context context = valueView.getContext();
        if (selectedValue == null || selectedValue.trim().isEmpty()) {
            valueView.setText(placeholderRes);
            valueView.setTextColor(ContextCompat.getColor(context, R.color.app_input_hint));
        } else {
            valueView.setText(selectedValue);
            valueView.setTextColor(ContextCompat.getColor(context, R.color.home_text_primary));
        }
    }

    /**
     * Configures checkable accessibility metadata on a custom checkbox row or touch target.
     */
    public static void attachCheckableAccessibility(
            @NonNull View targetView,
            @NonNull CheckedStateProvider stateProvider
    ) {
        ViewCompat.setAccessibilityDelegate(targetView, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(
                    @NonNull View host,
                    @NonNull AccessibilityNodeInfoCompat info
            ) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(CheckBox.class.getName());
                info.setCheckable(true);
                info.setChecked(stateProvider.isChecked());
            }
        });
    }

    /**
     * Applies checked/unchecked visual state to a custom rounded-square checkbox.
     */
    public static void applyCheckboxState(
            @Nullable View accessibilityView,
            @NonNull View boxView,
            @NonNull View checkView,
            boolean checked,
            boolean animate
    ) {
        boxView.setSelected(checked);
        float targetAlpha = checked ? 1f : 0f;
        float targetScale = checked ? 1f : 0.6f;

        checkView.animate().cancel();
        if (animate) {
            checkView.animate()
                    .alpha(targetAlpha)
                    .scaleX(targetScale)
                    .scaleY(targetScale)
                    .setDuration(CHECKBOX_ANIM_MS)
                    .start();
        } else {
            checkView.setAlpha(targetAlpha);
            checkView.setScaleX(targetScale);
            checkView.setScaleY(targetScale);
        }

        if (accessibilityView != null) {
            accessibilityView.sendAccessibilityEvent(
                    android.view.accessibility.AccessibilityEvent.TYPE_VIEW_SELECTED
            );
        }
    }

    /**
     * Applies an accent-colored clickable span to the first occurrence of {@code targetText}.
     */
    public static void applyAccentLinkSpan(
            @NonNull SpannableString spannable,
            @NonNull String fullText,
            @NonNull String targetText,
            int accentColor,
            boolean bold,
            @NonNull Runnable onClick
    ) {
        int start = fullText.indexOf(targetText);
        if (start < 0) {
            return;
        }
        spannable.setSpan(
                new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        onClick.run();
                    }

                    @Override
                    public void updateDrawState(@NonNull TextPaint ds) {
                        ds.setColor(accentColor);
                        ds.setUnderlineText(false);
                        ds.setFakeBoldText(bold);
                        ds.bgColor = Color.TRANSPARENT;
                    }
                },
                start,
                start + targetText.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
    }

    /**
     * Attaches span touch handling so tapping a {@link ClickableSpan} invokes only the link
     * without toggling the parent container, while tapping non-link text falls through to the container.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void attachSpanPassthroughTouch(
            @NonNull TextView textView,
            @NonNull SpannableString spannable
    ) {
        textView.setText(spannable);
        textView.setHighlightColor(Color.TRANSPARENT);
        textView.setClickable(false);
        textView.setLongClickable(false);
        ViewCompat.enableAccessibleClickableSpanSupport(textView);

        textView.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_UP) {
                return false;
            }
            Layout layout = textView.getLayout();
            if (layout == null) {
                return false;
            }
            int x = (int) event.getX() - textView.getTotalPaddingLeft() + textView.getScrollX();
            int y = (int) event.getY() - textView.getTotalPaddingTop() + textView.getScrollY();
            if (y < 0 || y >= layout.getHeight()) {
                return false;
            }
            int line = layout.getLineForVertical(y);
            if (x < layout.getLineLeft(line) || x > layout.getLineRight(line)) {
                return false;
            }
            int offset = layout.getOffsetForHorizontal(line, x);
            ClickableSpan[] spans = spannable.getSpans(offset, offset, ClickableSpan.class);
            if (spans.length == 0) {
                return false;
            }
            if (action == MotionEvent.ACTION_UP) {
                spans[0].onClick(textView);
            }
            return true;
        });
    }

    /**
     * Opens an external URL in the user's browser / Custom Tabs and preserves return navigation.
     */
    public static void openExternalUrl(
            @NonNull Context context,
            @NonNull View feedbackAnchor,
            @NonNull String url
    ) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Snackbar.make(feedbackAnchor, R.string.msg_browser_unavailable, Snackbar.LENGTH_SHORT)
                    .show();
        }
    }

    /**
     * Ensures focused inputs inside a {@link NestedScrollView} scroll cleanly into view
     * with breathing room when the soft keyboard appears.
     */
    public static void attachFocusScrollAssistance(
            @NonNull NestedScrollView scrollView,
            @NonNull View... inputs
    ) {
        for (View input : inputs) {
            attachFocusBehavior(scrollView, null, input);
        }
    }

    /**
     * Links focus state of {@code input} to {@code highlightTarget.setActivated(hasFocus)}
     * and ensures {@code highlightTarget} scrolls into view when focused.
     */
    public static void attachContainerFocusAndScroll(
            @NonNull NestedScrollView scrollView,
            @NonNull View highlightTarget,
            @NonNull View input
    ) {
        attachFocusBehavior(scrollView, highlightTarget, input);
    }

    private static void attachFocusBehavior(
            @NonNull NestedScrollView scrollView,
            @Nullable View highlightTarget,
            @NonNull View input
    ) {
        int extraBottomMarginPx = (int) (scrollView.getResources().getDisplayMetrics().density * 24f);
        View scrollTarget = highlightTarget != null ? highlightTarget : input;
        input.setOnFocusChangeListener((v, hasFocus) -> {
            if (highlightTarget != null) {
                highlightTarget.setActivated(hasFocus);
            }
            if (!hasFocus) {
                return;
            }
            scrollView.postDelayed(() -> {
                if (!scrollTarget.isAttachedToWindow()) {
                    return;
                }
                scrollTarget.requestRectangleOnScreen(
                        new Rect(0, 0, scrollTarget.getWidth(), scrollTarget.getHeight() + extraBottomMarginPx),
                        false
                );
            }, FOCUS_SCROLL_DELAY_MS);
        });
    }

    /**
     * Requests soft keyboard dismissal from the provided window-attached view.
     */
    public static void hideKeyboard(@Nullable View view) {
        if (view == null) {
            return;
        }
        InputMethodManager imm = (InputMethodManager) view.getContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
