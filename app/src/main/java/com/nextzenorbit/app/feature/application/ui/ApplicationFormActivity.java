package com.nextzenorbit.app.feature.application.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.ThemeManager;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ActivityApplicationFormBinding;
import com.nextzenorbit.app.databinding.ComponentApplicationNavigationBinding;

/**
 * Hosts the five-screen, two-stage candidate application form UI with a stable branded header,
 * unified five-node progress indicator, horizontally animated step fragments,
 * and a persistent bottom action area.
 */
public class ApplicationFormActivity extends AppCompatActivity
        implements ApplicationConsentFragment.OnConsentStateChangedListener {

    public static final int STEP_1 = 1;
    public static final int STEP_2 = 2;
    public static final int STEP_3 = 3;
    public static final int STEP_4 = 4;
    public static final int STEP_5 = 5;

    private static final String KEY_CURRENT_STEP = "app_form_current_step";
    private static final String TAG_STEP_1 = "application_step_1";
    private static final String TAG_STEP_2 = "application_step_2";
    private static final String TAG_STEP_3 = "application_step_3";
    private static final String TAG_STEP_4 = "application_step_4";
    private static final String TAG_STEP_5 = "application_step_5";

    private static final long STEP_TRANSITION_MS = 230L;
    private static final long PRIMARY_STATE_ANIM_MS = 180L;
    private static final float INCOMING_SLIDE_FRACTION = 0.35f;
    private static final float OUTGOING_SLIDE_FRACTION = 0.22f;
    private static final float PRESS_SCALE = 0.98f;
    private static final float DISABLED_BUTTON_ALPHA = 0.42f;
    private static final float ENABLED_BUTTON_ALPHA = 1.0f;

    private ActivityApplicationFormBinding binding;
    private ApplicationStepperController stepperController;
    private final FastOutSlowInInterpolator transitionInterpolator = new FastOutSlowInInterpolator();

    private int currentStep = STEP_1;
    private int currentImeOverlapPadding = 0;
    private float enabledPrimaryElevationPx = 0f;
    @Nullable
    private AnimatorSet activeStepAnimator;

    /**
     * Launches the candidate application form starting on Step 1.
     */
    public static void start(@NonNull Context context) {
        Intent intent = new Intent(context, ApplicationFormActivity.class);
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

        binding = ActivityApplicationFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiUtils.configureEdgeToEdge(this, binding.getRoot());

        if (savedInstanceState != null) {
            currentStep = savedInstanceState.getInt(KEY_CURRENT_STEP, STEP_1);
        }

        enabledPrimaryElevationPx = binding.includeApplicationNavigation.btnAppPrimary.getElevation();
        stepperController = new ApplicationStepperController(
                binding.includeApplicationHeader.includeApplicationStepper
        );

        applyWindowInsets();
        setupStepFragments();
        setupNavigationControls();
        setupBackNavigation();

        stepperController.setStep(currentStep, false);
        updateStepIndicatorUi(currentStep);
        updateBottomNavigationUi(currentStep, false);
    }

    private void applyWindowInsets() {
        final View headerView = binding.includeApplicationHeader.applicationHeaderContainer;
        final int headerStart = headerView.getPaddingStart();
        final int headerTop = headerView.getPaddingTop();
        final int headerEnd = headerView.getPaddingEnd();
        final int headerBottom = headerView.getPaddingBottom();

        final View navView = binding.includeApplicationNavigation.applicationNavigationContainer;
        final int navStart = navView.getPaddingStart();
        final int navTop = navView.getPaddingTop();
        final int navEnd = navView.getPaddingEnd();
        final int navBottom = navView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.applicationFormRoot, (view, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            Insets imeInsets = windowInsets.getInsets(WindowInsetsCompat.Type.ime());

            headerView.setPaddingRelative(
                    headerStart + sysInsets.left,
                    headerTop + sysInsets.top,
                    headerEnd + sysInsets.right,
                    headerBottom
            );

            navView.setPaddingRelative(
                    navStart + sysInsets.left,
                    navTop,
                    navEnd + sysInsets.right,
                    navBottom + sysInsets.bottom
            );

            int navHeight = navView.getHeight();
            int extraImePadding = Math.max(0, imeInsets.bottom - navHeight);
            if (extraImePadding != currentImeOverlapPadding) {
                currentImeOverlapPadding = extraImePadding;
                propagateImePaddingToFragments(extraImePadding);
            }

            return windowInsets;
        });
    }

    private void propagateImePaddingToFragments(int extraImePadding) {
        FragmentManager fm = getSupportFragmentManager();
        for (Fragment fragment : fm.getFragments()) {
            if (fragment instanceof BaseApplicationStepFragment) {
                ((BaseApplicationStepFragment) fragment).setImeBottomPadding(extraImePadding);
            }
        }
    }

    private void setupStepFragments() {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();

        Fragment step1 = findOrAddStepFragment(fm, ft, TAG_STEP_1, BasicInformationFragment.newInstance());
        Fragment step2 = findOrAddStepFragment(fm, ft, TAG_STEP_2, ProfessionalInformationFragment.newInstance());
        Fragment step3 = findOrAddStepFragment(fm, ft, TAG_STEP_3, OnlinePresenceFragment.newInstance());
        Fragment step4 = findOrAddStepFragment(fm, ft, TAG_STEP_4, VoluntaryIdentificationFragment.newInstance());
        Fragment step5 = findOrAddStepFragment(fm, ft, TAG_STEP_5, ApplicationConsentFragment.newInstance());

        Fragment[] steps = {step1, step2, step3, step4, step5};
        for (int i = 0; i < steps.length; i++) {
            if (i + 1 == currentStep) {
                ft.show(steps[i]);
            } else {
                ft.hide(steps[i]);
            }
        }
        ft.commitNow();
    }

    @NonNull
    private Fragment findOrAddStepFragment(
            @NonNull FragmentManager fm,
            @NonNull FragmentTransaction ft,
            @NonNull String tag,
            @NonNull Fragment fallback
    ) {
        Fragment existing = fm.findFragmentByTag(tag);
        if (existing != null) {
            return existing;
        }
        ft.add(R.id.fragment_container_application_step, fallback, tag);
        return fallback;
    }

    private void setupNavigationControls() {
        ComponentApplicationNavigationBinding nav = binding.includeApplicationNavigation;

        UiUtils.attachPressScaleFeedback(nav.btnAppBack, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(nav.btnAppPrimary, PRESS_SCALE);

        nav.btnAppBack.setOnClickListener(v -> {
            if (currentStep > STEP_1) {
                navigateToStep(currentStep - 1, false);
            }
        });

        nav.btnAppPrimary.setOnClickListener(v -> {
            if (currentStep < STEP_5) {
                navigateToStep(currentStep + 1, true);
            } else {
                onSubmitForReviewPlaceholderClicked(v);
            }
        });
    }

    private void onSubmitForReviewPlaceholderClicked(@NonNull View anchor) {
        Fragment step5 = getFragmentForStep(STEP_5);
        if (!(step5 instanceof ApplicationConsentFragment)
                || !((ApplicationConsentFragment) step5).isAllConsentsAccepted()) {
            return;
        }
        // Development placeholder only: submission, JSON serialization, and backend APIs
        // are intentionally deferred to a future integration phase.
        FormFieldHelper.hideKeyboard(anchor);
        Snackbar.make(
                binding.applicationFormRoot,
                R.string.msg_submit_review_placeholder,
                Snackbar.LENGTH_SHORT
        ).show();
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (activeStepAnimator != null) {
                    return;
                }
                if (currentStep > STEP_1) {
                    navigateToStep(currentStep - 1, false);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void navigateToStep(int targetStep, boolean forward) {
        if (targetStep == currentStep || targetStep < STEP_1 || targetStep > STEP_5) {
            return;
        }
        if (activeStepAnimator != null) {
            return;
        }

        FormFieldHelper.hideKeyboard(getCurrentFocus() != null
                ? getCurrentFocus()
                : binding.applicationFormRoot);

        Fragment outgoing = getFragmentForStep(currentStep);
        Fragment incoming = getFragmentForStep(targetStep);
        if (outgoing == null || incoming == null) {
            return;
        }

        currentStep = targetStep;
        stepperController.setStep(currentStep, true);
        updateStepIndicatorUi(currentStep);
        updateBottomNavigationUi(currentStep, true);

        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction()
                .show(incoming)
                .commitNow();

        if (incoming instanceof BaseApplicationStepFragment) {
            ((BaseApplicationStepFragment) incoming).resetScrollToTop();
            ((BaseApplicationStepFragment) incoming).setImeBottomPadding(currentImeOverlapPadding);
        }

        View outgoingView = outgoing.getView();
        View incomingView = incoming.getView();
        int containerWidth = binding.fragmentContainerApplicationStep.getWidth();

        boolean canAnimate = outgoingView != null
                && incomingView != null
                && containerWidth > 0
                && UiUtils.areAnimationsEnabled(this);

        if (!canAnimate) {
            fm.beginTransaction()
                    .hide(outgoing)
                    .commitNow();
            return;
        }

        boolean isRtl = binding.fragmentContainerApplicationStep.getLayoutDirection()
                == View.LAYOUT_DIRECTION_RTL;
        int directionSign = (forward ? 1 : -1) * (isRtl ? -1 : 1);

        float incomingStartX = containerWidth * INCOMING_SLIDE_FRACTION * directionSign;
        float outgoingEndX = -containerWidth * OUTGOING_SLIDE_FRACTION * directionSign;

        incomingView.setTranslationX(incomingStartX);
        incomingView.setAlpha(0f);
        incomingView.bringToFront();

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(outgoingView, View.TRANSLATION_X, 0f, outgoingEndX),
                ObjectAnimator.ofFloat(outgoingView, View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(incomingView, View.TRANSLATION_X, incomingStartX, 0f),
                ObjectAnimator.ofFloat(incomingView, View.ALPHA, 0f, 1f)
        );
        set.setDuration(STEP_TRANSITION_MS);
        set.setInterpolator(transitionInterpolator);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                finalizeStepSwap(outgoing, outgoingView, incomingView);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                finalizeStepSwap(outgoing, outgoingView, incomingView);
            }
        });
        activeStepAnimator = set;
        set.start();
    }

    private void finalizeStepSwap(
            @NonNull Fragment outgoing,
            @NonNull View outgoingView,
            @NonNull View incomingView
    ) {
        activeStepAnimator = null;
        if (!isFinishing() && !isDestroyed()) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .hide(outgoing)
                    .commitNowAllowingStateLoss();
        }
        outgoingView.setTranslationX(0f);
        outgoingView.setAlpha(1f);
        incomingView.setTranslationX(0f);
        incomingView.setAlpha(1f);
    }

    @Nullable
    private Fragment getFragmentForStep(int step) {
        String tag;
        if (step == STEP_1) {
            tag = TAG_STEP_1;
        } else if (step == STEP_2) {
            tag = TAG_STEP_2;
        } else if (step == STEP_3) {
            tag = TAG_STEP_3;
        } else if (step == STEP_4) {
            tag = TAG_STEP_4;
        } else {
            tag = TAG_STEP_5;
        }
        return getSupportFragmentManager().findFragmentByTag(tag);
    }

    private void updateStepIndicatorUi(int step) {
        if (binding == null) {
            return;
        }
        int stepNameRes;
        switch (step) {
            case STEP_2:
                stepNameRes = R.string.app_step_2_name;
                break;
            case STEP_3:
                stepNameRes = R.string.app_step_3_name;
                break;
            case STEP_4:
                stepNameRes = R.string.app_step_4_name;
                break;
            case STEP_5:
                stepNameRes = R.string.app_step_5_name;
                break;
            case STEP_1:
            default:
                stepNameRes = R.string.app_step_1_name;
                break;
        }
        String stepName = getString(stepNameRes);
        String text = getString(R.string.app_step_indicator_fmt, step, stepName);
        binding.includeApplicationHeader.tvApplicationStepIndicator.setText(text);
    }

    private void updateBottomNavigationUi(int step, boolean animatePrimaryState) {
        ComponentApplicationNavigationBinding nav = binding.includeApplicationNavigation;
        if (step == STEP_1) {
            nav.btnAppBack.setVisibility(View.GONE);
            nav.btnAppPrimary.setText(R.string.app_action_next);
            nav.btnAppPrimary.setIconResource(R.drawable.ic_arrow_right);
            updatePrimaryButtonEnabledState(true, animatePrimaryState);
        } else if (step == STEP_2 || step == STEP_4) {
            nav.btnAppBack.setVisibility(View.VISIBLE);
            nav.btnAppPrimary.setText(R.string.app_action_next);
            nav.btnAppPrimary.setIconResource(R.drawable.ic_arrow_right);
            updatePrimaryButtonEnabledState(true, animatePrimaryState);
        } else if (step == STEP_3) {
            nav.btnAppBack.setVisibility(View.VISIBLE);
            nav.btnAppPrimary.setText(R.string.app_action_continue);
            nav.btnAppPrimary.setIconResource(R.drawable.ic_arrow_right);
            updatePrimaryButtonEnabledState(true, animatePrimaryState);
        } else {
            nav.btnAppBack.setVisibility(View.VISIBLE);
            nav.btnAppPrimary.setText(R.string.app_action_submit_review);
            nav.btnAppPrimary.setIconResource(R.drawable.ic_check);
            Fragment step5 = getFragmentForStep(STEP_5);
            boolean ready = step5 instanceof ApplicationConsentFragment
                    && ((ApplicationConsentFragment) step5).isAllConsentsAccepted();
            updatePrimaryButtonEnabledState(ready, animatePrimaryState);
        }
    }

    private void updatePrimaryButtonEnabledState(boolean enabled, boolean animate) {
        MaterialButton primaryButton = binding.includeApplicationNavigation.btnAppPrimary;
        primaryButton.setEnabled(enabled);
        primaryButton.setElevation(enabled ? enabledPrimaryElevationPx : 0f);

        float targetAlpha = enabled ? ENABLED_BUTTON_ALPHA : DISABLED_BUTTON_ALPHA;
        primaryButton.animate().cancel();
        if (animate && UiUtils.areAnimationsEnabled(this)) {
            primaryButton.animate()
                    .alpha(targetAlpha)
                    .setDuration(PRIMARY_STATE_ANIM_MS)
                    .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                    .start();
        } else {
            primaryButton.setAlpha(targetAlpha);
        }
    }

    @Override
    public void onConsentStateChanged(boolean allRequiredConsentsAccepted) {
        if (binding != null && currentStep == STEP_5) {
            updatePrimaryButtonEnabledState(allRequiredConsentsAccepted, true);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_CURRENT_STEP, currentStep);
    }

    @Override
    protected void onDestroy() {
        if (activeStepAnimator != null) {
            activeStepAnimator.removeAllListeners();
            activeStepAnimator.cancel();
            activeStepAnimator = null;
        }
        if (stepperController != null) {
            stepperController.destroy();
            stepperController = null;
        }
        if (binding != null) {
            binding.includeApplicationNavigation.btnAppPrimary.animate().cancel();
            binding = null;
        }
        super.onDestroy();
    }
}
