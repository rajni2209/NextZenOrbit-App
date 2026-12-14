package com.nextzenorbit.app.feature.legal.ui;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.nextzenorbit.app.R;

/**
 * Shared text styling helper for legal policy bold prefixes, inline clickable policy links,
 * and mailto email spans with clipboard fallback when no mail app is installed.
 */
final class PolicySpannableHelper {

    private PolicySpannableHelper() {
        // Utility holder
    }

    @NonNull
    static CharSequence formatBoldPrefix(
            @NonNull Context context,
            @NonNull String fullText,
            @NonNull String boldPrefix
    ) {
        int index = fullText.indexOf(boldPrefix);
        if (index < 0) {
            return fullText;
        }
        SpannableString spannable = new SpannableString(fullText);
        int end = index + boldPrefix.length();
        spannable.setSpan(new StyleSpan(Typeface.BOLD), index, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(
                new ForegroundColorSpan(ContextCompat.getColor(context, R.color.home_text_primary)),
                index,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        return spannable;
    }

    @NonNull
    static CharSequence formatClickableEmail(
            @NonNull View anchorView,
            @NonNull String fullText,
            @NonNull String email
    ) {
        int index = fullText.indexOf(email);
        if (index < 0) {
            return fullText;
        }
        Context context = anchorView.getContext();
        int accentColor = ContextCompat.getColor(context, R.color.brand_secondary);
        SpannableString spannable = new SpannableString(fullText);
        spannable.setSpan(
                new AccentClickableSpan(accentColor) {
                    @Override
                    public void onClick(@NonNull View widget) {
                        openEmailWithFallback(widget, email);
                    }
                },
                index,
                index + email.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        return spannable;
    }

    @NonNull
    static CharSequence formatClickablePolicyLink(
            @NonNull Context context,
            @NonNull String fullText,
            @NonNull String linkText,
            @NonNull Runnable onLinkClicked
    ) {
        int index = fullText.indexOf(linkText);
        if (index < 0) {
            return fullText;
        }
        int accentColor = ContextCompat.getColor(context, R.color.brand_secondary);
        SpannableString spannable = new SpannableString(fullText);
        spannable.setSpan(
                new AccentClickableSpan(accentColor) {
                    @Override
                    public void onClick(@NonNull View widget) {
                        onLinkClicked.run();
                    }
                },
                index,
                index + linkText.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        return spannable;
    }

    private static void openEmailWithFallback(@NonNull View anchorView, @NonNull String email) {
        Context context = anchorView.getContext();
        Intent mailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email));
        try {
            context.startActivity(mailIntent);
        } catch (ActivityNotFoundException error) {
            Snackbar.make(anchorView, R.string.msg_no_email_app, Snackbar.LENGTH_LONG)
                    .setAction(R.string.action_copy_email, v -> copyEmailToClipboard(anchorView, email))
                    .show();
        }
    }

    private static void copyEmailToClipboard(@NonNull View anchorView, @NonNull String email) {
        Context context = anchorView.getContext();
        ClipboardManager clipboard =
                (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(email, email));
            String confirmation = context.getString(R.string.msg_email_copied, email);
            Snackbar.make(anchorView, confirmation, Snackbar.LENGTH_SHORT).show();
        }
    }

    private abstract static class AccentClickableSpan extends ClickableSpan {

        private final int color;

        AccentClickableSpan(int color) {
            this.color = color;
        }

        @Override
        public void updateDrawState(@NonNull TextPaint ds) {
            ds.setColor(color);
            ds.setUnderlineText(true);
            ds.setFakeBoldText(true);
            ds.bgColor = Color.TRANSPARENT;
        }
    }
}
