package com.nextzenorbit.app.feature.auth.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.ThemeManager;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentAuthHeaderBinding;

/**
 * Shared base Activity for authentication screens handling DayNight theme restoration,
 * minimal centered header, edge-to-edge system bar insets, orbital background/card
 * entrance and exit transitions, duplicate launch protection, and placeholder actions.
 */
public abstract class BaseAuthActivity extends AppCompatActivity {

    private static final long ENTRANCE_DURATION_MS = 270L;
    private static final float CARD_ENTER_SCALE = 0.97f;

    @Nullable
    private View rootContainer;
    @Nullable
    private View cardContainer;
    @Nullable
    private AnimatorSet activeTransition;
    private boolean isExiting = false;
    private boolean isNavigationLocked = false;

    /**
     * Launches an authentication Activity with single-top protection and seamless transition.
     */
    protected static void launchAuthActivity(
            @NonNull Context context,
            @NonNull Class<? extends BaseAuthActivity> targetActivity
    ) {
        Intent intent = new Intent(context, targetActivity);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (UiUtils.areAnimationsEnabled(context)) {
            Bundle options = ActivityOptions.makeCustomAnimation(
                    context,
                    R.anim.auth_window_enter,
                    R.anim.walkthrough_hold
            ).toBundle();
            context.startActivity(intent, options);
        } else {
            context.startActivity(intent);
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        UiUtils.configureEdgeToEdge(this, getWindow().getDecorView());
    }

    @Override
    protected void onResume() {
        super.onResume();
        isNavigationLocked = false;
    }

    /**
     * Initializes shared header chrome, safe-area insets, back navigation, and card transition.
     */
    protected final void initializeAuthChrome(
            @NonNull View rootView,
            @NonNull ComponentAuthHeaderBinding headerBinding,
            @NonNull View scrollContainer,
            @NonNull View authCardView,
            @Nullable Bundle savedInstanceState
    ) {
        this.rootContainer = rootView;
        this.cardContainer = authCardView;

        UiUtils.configureEdgeToEdge(this, rootView);
        applyAuthWindowInsets(rootView, headerBinding.authHeaderContainer, scrollContainer);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishWithAuthExit();
            }
        });

        runEntranceIfNeeded(savedInstanceState);
    }

    private void applyAuthWindowInsets(
            @NonNull View rootView,
            @NonNull View headerView,
            @NonNull View scrollView
    ) {
        final int headerStart = headerView.getPaddingStart();
        final int headerTop = headerView.getPaddingTop();
        final int headerEnd = headerView.getPaddingEnd();
        final int headerBottom = headerView.getPaddingBottom();

        final int scrollStart = scrollView.getPaddingStart();
        final int scrollTop = scrollView.getPaddingTop();
        final int scrollEnd = scrollView.getPaddingEnd();
        final int scrollBottom = scrollView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            headerView.setPaddingRelative(
                    headerStart + insets.left,
                    headerTop + insets.top,
                    headerEnd + insets.right,
                    headerBottom
            );

            scrollView.setPaddingRelative(
                    scrollStart + insets.left,
                    scrollTop,
                    scrollEnd + insets.right,
                    scrollBottom + insets.bottom
            );

            return windowInsets;
        });
    }

    private void runEntranceIfNeeded(@Nullable Bundle savedInstanceState) {
        if (cardContainer == null) {
            return;
        }
        if (savedInstanceState != null || !UiUtils.areAnimationsEnabled(this)) {
            cardContainer.setAlpha(1f);
            cardContainer.setTranslationY(0f);
            cardContainer.setScaleX(1f);
            cardContainer.setScaleY(1f);
            return;
        }

        float offsetPx = getResources().getDimension(R.dimen.auth_transition_translation_y);
        cardContainer.setAlpha(0f);
        cardContainer.setTranslationY(offsetPx);
        cardContainer.setScaleX(CARD_ENTER_SCALE);
        cardContainer.setScaleY(CARD_ENTER_SCALE);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(cardContainer, View.ALPHA, 0f, 1f),
                ObjectAnimator.ofFloat(cardContainer, View.TRANSLATION_Y, offsetPx, 0f),
                ObjectAnimator.ofFloat(cardContainer, View.SCALE_X, CARD_ENTER_SCALE, 1f),
                ObjectAnimator.ofFloat(cardContainer, View.SCALE_Y, CARD_ENTER_SCALE, 1f)
        );
        set.setDuration(ENTRANCE_DURATION_MS);
        set.setInterpolator(UiUtils.DECELERATE_INTERPOLATOR);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                activeTransition = null;
            }
        });
        activeTransition = set;
        set.start();
    }

    protected final boolean tryAcquireNavigationLock() {
        if (isExiting || isNavigationLocked) {
            return false;
        }
        isNavigationLocked = true;
        return true;
    }

    protected final void showAuthPlaceholderFeedback(@StringRes int messageRes) {
        if (rootContainer == null || isExiting) {
            return;
        }
        Snackbar.make(rootContainer, messageRes, Snackbar.LENGTH_SHORT).show();
    }

    @SuppressWarnings("deprecation")
    protected final void finishWithAuthExit() {
        if (isExiting) {
            return;
        }
        isExiting = true;
        cancelActiveTransition();
        finish();
        if (!UiUtils.areAnimationsEnabled(this)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0);
            } else {
                overridePendingTransition(0, 0);
            }
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                    OVERRIDE_TRANSITION_CLOSE,
                    R.anim.walkthrough_hold,
                    R.anim.auth_window_exit
            );
        } else {
            overridePendingTransition(R.anim.walkthrough_hold, R.anim.auth_window_exit);
        }
    }

    private void cancelActiveTransition() {
        if (activeTransition != null) {
            AnimatorSet toCancel = activeTransition;
            activeTransition = null;
            toCancel.removeAllListeners();
            toCancel.cancel();
        }
    }

    @Override
    protected void onDestroy() {
        cancelActiveTransition();
        rootContainer = null;
        cardContainer = null;
        super.onDestroy();
    }
}
