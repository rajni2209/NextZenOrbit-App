package com.nextzenorbit.app.feature.auth.ui;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ActivitySignUpBinding;
import com.nextzenorbit.app.feature.application.ui.ApplicationFormActivity;
import com.nextzenorbit.app.feature.legal.model.PolicyType;
import com.nextzenorbit.app.feature.legal.ui.LegalPoliciesActivity;

/**
 * Native "Create your account" registration screen reached from Apply to Join / Apply CTAs.
 * Enforces explicit Terms &amp; Privacy consent prior to enabling Google registration and
 * exposes clean integration hooks for Credential Manager, Legal detail routing, and Sign In.
 */
public class SignUpActivity extends BaseAuthActivity {

    private static final String KEY_CONSENT_ACCEPTED = "signup_consent_accepted";
    private static final float DISABLED_BUTTON_ALPHA = 0.42f;
    private static final float ENABLED_BUTTON_ALPHA = 1.0f;
    private static final float PRESS_SCALE = 0.98f;
    private static final long STATE_TRANSITION_MS = 180L;

    private ActivitySignUpBinding binding;
    private float enabledGoogleElevationPx;

    /**
     * Launches the Create your account screen with duplicate-screen guard.
     */
    public static void start(@NonNull Context context) {
        launchAuthActivity(context, SignUpActivity.class);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        enabledGoogleElevationPx = binding.includeGoogleAuthButton.btnGoogleAuth.getElevation();

        initializeAuthChrome(
                binding.getRoot(),
                binding.includeAuthHeader,
                binding.nsvAuthSignup,
                binding.cardSignup,
                savedInstanceState
        );

        boolean initialConsent = savedInstanceState != null
                && savedInstanceState.getBoolean(KEY_CONSENT_ACCEPTED, false);
        binding.cbTermsConsent.setChecked(initialConsent);

        setupConsentSection();
        setupGoogleButton();
        setupFooterSignInText();
        updateGoogleButtonState(false);
    }

    private void setupConsentSection() {
        binding.llConsentContainer.setOnClickListener(v -> binding.cbTermsConsent.toggle());
        binding.cbTermsConsent.setOnCheckedChangeListener((buttonView, isChecked) ->
                updateGoogleButtonState(true)
        );

        String fullText = getString(R.string.auth_signup_consent_full);
        String termsText = getString(R.string.auth_signup_consent_terms);
        String privacyText = getString(R.string.auth_signup_consent_privacy);
        int accentColor = ContextCompat.getColor(this, R.color.brand_primary);

        SpannableString spannable = new SpannableString(fullText);
        applyAccentSpan(spannable, fullText, termsText, accentColor,
                () -> onOpenPolicyRequested(PolicyType.TERMS_OF_SERVICE));
        applyAccentSpan(spannable, fullText, privacyText, accentColor,
                () -> onOpenPolicyRequested(PolicyType.PRIVACY_POLICY));

        binding.tvConsentText.setText(spannable);
        binding.tvConsentText.setMovementMethod(LinkMovementMethod.getInstance());
        binding.tvConsentText.setHighlightColor(Color.TRANSPARENT);
    }

    private void setupGoogleButton() {
        MaterialButton googleButton = binding.includeGoogleAuthButton.btnGoogleAuth;
        UiUtils.attachPressScaleFeedback(googleButton, PRESS_SCALE);
        googleButton.setOnClickListener(v -> {
            if (binding.cbTermsConsent.isChecked()) {
                onContinueWithGoogleClicked();
            }
        });
    }

    private void setupFooterSignInText() {
        String fullText = getString(R.string.auth_signup_footer_full);
        String signInText = getString(R.string.auth_signup_footer_sign_in);
        int accentColor = ContextCompat.getColor(this, R.color.brand_primary);

        SpannableString spannable = new SpannableString(fullText);
        applyAccentSpan(spannable, fullText, signInText, accentColor, this::navigateToSignIn);

        binding.tvSignupFooterSignIn.setText(spannable);
        binding.tvSignupFooterSignIn.setMovementMethod(LinkMovementMethod.getInstance());
        binding.tvSignupFooterSignIn.setHighlightColor(Color.TRANSPARENT);
    }

    private void updateGoogleButtonState(boolean animate) {
        boolean accepted = binding.cbTermsConsent.isChecked();
        MaterialButton googleButton = binding.includeGoogleAuthButton.btnGoogleAuth;
        googleButton.setEnabled(accepted);
        googleButton.setElevation(accepted ? enabledGoogleElevationPx : 0f);

        float targetAlpha = accepted ? ENABLED_BUTTON_ALPHA : DISABLED_BUTTON_ALPHA;
        googleButton.animate().cancel();
        if (animate && UiUtils.areAnimationsEnabled(this)) {
            googleButton.animate()
                    .alpha(targetAlpha)
                    .setDuration(STATE_TRANSITION_MS)
                    .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                    .start();
        } else {
            googleButton.setAlpha(targetAlpha);
        }
    }

    /**
     * Future integration point: Google Credential Manager registration, candidate profile
     * completion, resume upload, and admission review submission.
     *
     * <p>During debug development, bypasses authentication directly into the application form
     * without initiating Google auth or creating a fake session.
     */
    protected void onContinueWithGoogleClicked() {
        if (isDebuggable()) {
            if (!tryAcquireNavigationLock()) {
                return;
            }
            ApplicationFormActivity.start(this);
            return;
        }
        showAuthPlaceholderFeedback(R.string.msg_auth_google_placeholder);
    }

    private boolean isDebuggable() {
        return (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    protected void onOpenPolicyRequested(@NonNull PolicyType policyType) {
        if (!tryAcquireNavigationLock()) {
            return;
        }
        LegalPoliciesActivity.startWithPolicy(this, policyType);
    }

    private void navigateToSignIn() {
        if (!tryAcquireNavigationLock()) {
            return;
        }
        SignInActivity.start(this);
    }

    private static void applyAccentSpan(
            @NonNull SpannableString spannable,
            @NonNull String fullText,
            @NonNull String targetText,
            int accentColor,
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
                        ds.setFakeBoldText(true);
                        ds.bgColor = Color.TRANSPARENT;
                    }
                },
                start,
                start + targetText.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (binding != null) {
            outState.putBoolean(KEY_CONSENT_ACCEPTED, binding.cbTermsConsent.isChecked());
        }
    }

    @Override
    protected void onDestroy() {
        if (binding != null) {
            binding.includeGoogleAuthButton.btnGoogleAuth.animate().cancel();
            binding = null;
        }
        super.onDestroy();
    }
}
