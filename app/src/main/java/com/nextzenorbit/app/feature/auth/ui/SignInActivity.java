package com.nextzenorbit.app.feature.auth.ui;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ActivitySignInBinding;
import com.nextzenorbit.app.feature.dashboard.ui.DashboardActivity;

/**
 * Native "Welcome back" authentication screen supporting Google sign-in and an Email SSO hook.
 */
public class SignInActivity extends BaseAuthActivity {

    private static final float PRESS_SCALE = 0.98f;

    private ActivitySignInBinding binding;

    /**
     * Launches the Welcome back sign-in screen with duplicate-screen guard.
     */
    public static void start(@NonNull Context context) {
        launchAuthActivity(context, SignInActivity.class);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initializeAuthChrome(
                binding.getRoot(),
                binding.includeAuthHeader,
                binding.nsvAuthSignin,
                binding.cardSignin,
                savedInstanceState
        );

        setupActions();
    }

    private void setupActions() {
        MaterialButton googleButton = binding.includeGoogleAuthButton.btnGoogleAuth;
        googleButton.setEnabled(true);
        googleButton.setAlpha(1.0f);
        UiUtils.attachPressScaleFeedback(googleButton, PRESS_SCALE);
        googleButton.setOnClickListener(v -> onContinueWithGoogleClicked());

        UiUtils.attachPressScaleFeedback(binding.btnEmailSso, PRESS_SCALE);
        binding.btnEmailSso.setOnClickListener(v -> onSignInWithEmailSsoClicked());
    }

    /**
     * Future integration point: Android Credential Manager Google sign-in and backend session fetch.
     *
     * <p>During debug development, navigates directly to the candidate dashboard without
     * opening the Google account selector, authenticating, or creating a fake session.
     */
    protected void onContinueWithGoogleClicked() {
        if (isDebuggable()) {
            if (!tryAcquireNavigationLock()) {
                return;
            }
            DashboardActivity.start(this);
            return;
        }
        showAuthPlaceholderFeedback(R.string.msg_auth_google_placeholder);
    }

    private boolean isDebuggable() {
        return (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    /**
     * Future integration point: Enterprise Email SSO sign-in flow.
     */
    protected void onSignInWithEmailSsoClicked() {
        showAuthPlaceholderFeedback(R.string.msg_auth_sso_placeholder);
    }

    @Override
    protected void onDestroy() {
        binding = null;
        super.onDestroy();
    }
}
