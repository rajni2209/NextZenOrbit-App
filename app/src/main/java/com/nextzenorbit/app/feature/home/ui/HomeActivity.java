package com.nextzenorbit.app.feature.home.ui;

import android.app.ActivityOptions;
import android.content.Intent;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.ThemeManager;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ActivityHomeBinding;
import com.nextzenorbit.app.feature.auth.ui.SignInActivity;
import com.nextzenorbit.app.feature.auth.ui.SignUpActivity;
import com.nextzenorbit.app.feature.legal.ui.LegalPoliciesActivity;
import com.nextzenorbit.app.feature.splash.ui.SplashAnimationController;
import com.nextzenorbit.app.feature.walkthrough.ui.HowItWorksActivity;

/**
 * Public landing screen for NextZen Orbit displaying the sticky header and hero section.
 * Coordinates the AndroidX SplashScreen handoff into the Orbital Reveal + Logo-to-Header
 * transition on new task / post-recents-removal / cold launches, restores persisted DayNight theme
 * before rendering, and preserves scroll state across theme switches.
 */
public class HomeActivity extends AppCompatActivity {

    private static final String KEY_SCROLL_Y = "home_scroll_y";
    private static final float LARGE_FONT_SCALE_THRESHOLD = 1.15f;

    // Process-scoped task & exit tracking (never persisted to SharedPreferences):
    // distinguishes new task / recents-removal relaunches from Back-finish warm recreations
    // even when Android retains the application process after removing the task from recents.
    private static int lastKnownTaskId = -1;
    private static boolean lastExitWasBackFinish = false;
    private static boolean pendingTaskRelaunchSplash = false;

    private ActivityHomeBinding binding;
    private View.OnLayoutChangeListener headingGradientListener;
    @Nullable
    private SplashAnimationController splashAnimationController;
    @Nullable
    private OnBackPressedCallback backPressedCallback;
    private boolean isNavigationLocked = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        final SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);

        final int currentTaskId = getTaskId();
        final boolean consumedBackClose = lastExitWasBackFinish;
        final boolean wasTaskDestroyedWithoutBack = pendingTaskRelaunchSplash;
        lastExitWasBackFinish = false;
        pendingTaskRelaunchSplash = false;

        final boolean isNewTask = lastKnownTaskId == -1 || currentTaskId != lastKnownTaskId;
        final boolean animationsEnabled = UiUtils.areAnimationsEnabled(this);
        final boolean shouldAnimateSplash = savedInstanceState == null
                && !consumedBackClose
                && (isNewTask || wasTaskDestroyedWithoutBack)
                && animationsEnabled;
        lastKnownTaskId = currentTaskId;

        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiUtils.configureEdgeToEdge(this, binding.getRoot());
        if (savedInstanceState != null) {
            final View decorView = getWindow().getDecorView();
            decorView.post(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
                    WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
                    ViewCompat.requestApplyInsets(decorView);
                }
            });
        }

        applyWindowInsets();
        applyAccessibilityHeroSpacing();
        setupHeadingTextGradient();
        setupClickListeners();
        setupBackNavigationTracking();
        restoreScrollPosition(savedInstanceState);
        configureSplashTransition(splashScreen, shouldAnimateSplash);
    }

    private void setupBackNavigationTracking() {
        backPressedCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                lastExitWasBackFinish = true;
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, backPressedCallback);
    }

    private void configureSplashTransition(
            @NonNull SplashScreen splashScreen,
            boolean shouldAnimateSplash
    ) {
        if (!shouldAnimateSplash) {
            SplashAnimationController.restoreHomeViewsImmediate(binding);
            splashScreen.setOnExitAnimationListener(splashScreenView -> {
                splashScreenView.remove();
                if (binding != null && !isFinishing() && !isDestroyed()) {
                    SplashAnimationController.restoreHomeViewsImmediate(binding);
                }
            });
            return;
        }

        splashAnimationController = new SplashAnimationController(binding);
        splashAnimationController.prepareForLaunchAnimation();
        splashScreen.setOnExitAnimationListener(splashScreenView -> {
            if (splashAnimationController != null && !isFinishing() && !isDestroyed()) {
                splashAnimationController.startWithSystemSplash(splashScreenView);
            } else {
                splashScreenView.remove();
                if (binding != null && !isFinishing() && !isDestroyed()) {
                    SplashAnimationController.restoreHomeViewsImmediate(binding);
                }
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (binding != null) {
            outState.putInt(KEY_SCROLL_Y, binding.nsvHomeContent.getScrollY());
        }
    }

    private void applyWindowInsets() {
        final View headerView = binding.includeHomeHeader.headerContainer;
        final int headerStart = headerView.getPaddingStart();
        final int headerTop = headerView.getPaddingTop();
        final int headerEnd = headerView.getPaddingEnd();
        final int headerBottom = headerView.getPaddingBottom();

        final View scrollView = binding.nsvHomeContent;
        final int scrollStart = scrollView.getPaddingStart();
        final int scrollTop = scrollView.getPaddingTop();
        final int scrollEnd = scrollView.getPaddingEnd();
        final int scrollBottom = scrollView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.homeRoot, (view, windowInsets) -> {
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

    private void applyAccessibilityHeroSpacing() {
        if (getResources().getConfiguration().fontScale > LARGE_FONT_SCALE_THRESHOLD) {
            View heroContainer = binding.includeHeroSection.heroSectionContainer;
            int compactTop = getResources().getDimensionPixelSize(R.dimen.hero_top_spacing_compact);
            heroContainer.setPaddingRelative(
                    heroContainer.getPaddingStart(),
                    compactTop,
                    heroContainer.getPaddingEnd(),
                    heroContainer.getPaddingBottom()
            );
        }
    }

    private void restoreScrollPosition(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            return;
        }
        final int savedScrollY = savedInstanceState.getInt(KEY_SCROLL_Y, 0);
        if (savedScrollY > 0) {
            binding.nsvHomeContent.post(() -> {
                if (binding != null) {
                    binding.nsvHomeContent.scrollTo(0, savedScrollY);
                }
            });
        }
    }

    private void setupHeadingTextGradient() {
        final TextView gradientHeading = binding.includeHeroSection.tvHeroHeadingLine2;
        final int[] gradientColors = new int[]{
                ContextCompat.getColor(this, R.color.brand_primary),
                ContextCompat.getColor(this, R.color.brand_secondary),
                ContextCompat.getColor(this, R.color.brand_purple)
        };

        headingGradientListener = (v, left, top, right, bottom,
                                   oldLeft, oldTop, oldRight, oldBottom) -> {
            int newWidth = right - left;
            int oldWidth = oldRight - oldLeft;
            if (newWidth > 0 && newWidth != oldWidth) {
                applyHorizontalGradient(gradientHeading, newWidth, gradientColors);
            }
        };
        gradientHeading.addOnLayoutChangeListener(headingGradientListener);

        gradientHeading.post(() -> {
            if (binding == null) {
                return;
            }
            int currentWidth = gradientHeading.getWidth();
            if (currentWidth <= 0) {
                gradientHeading.measure(
                        View.MeasureSpec.UNSPECIFIED,
                        View.MeasureSpec.UNSPECIFIED
                );
                applyHorizontalGradient(
                        gradientHeading,
                        gradientHeading.getMeasuredWidth(),
                        gradientColors
                );
            } else {
                applyHorizontalGradient(gradientHeading, currentWidth, gradientColors);
            }
        });
    }

    private void applyHorizontalGradient(
            @NonNull TextView textView,
            int viewWidth,
            @NonNull int[] colors
    ) {
        float effectiveWidth = Math.max(
                1f,
                viewWidth - textView.getPaddingLeft() - textView.getPaddingRight()
        );
        Shader shader = new LinearGradient(
                0f,
                0f,
                effectiveWidth,
                0f,
                colors,
                null,
                Shader.TileMode.CLAMP
        );
        textView.getPaint().setShader(shader);
        textView.invalidate();
    }

    private void setupClickListeners() {
        binding.includeHomeHeader.ivBrandLogo.setOnClickListener(
                v -> binding.nsvHomeContent.smoothScrollTo(0, 0)
        );
        binding.includeHomeHeader.btnHeaderSignIn.setOnClickListener(
                v -> {
                    if (tryAcquireNavigationLock()) {
                        SignInActivity.start(this);
                    }
                }
        );
        binding.includeHomeHeader.btnHeaderThemeToggle.setOnClickListener(
                v -> ThemeManager.toggleTheme(this)
        );

        binding.includeHeroSection.btnApplyToJoin.setOnClickListener(
                v -> {
                    if (tryAcquireNavigationLock()) {
                        SignUpActivity.start(this);
                    }
                }
        );
        binding.includeHeroSection.btnHowItWorks.setOnClickListener(
                v -> launchScreenWithTransition(HowItWorksActivity.class)
        );

        View legalFooterBtn = binding.includeHomeFooter.btnFooterLegal;
        UiUtils.attachPressScaleFeedback(legalFooterBtn, 0.96f);
        legalFooterBtn.setOnClickListener(
                v -> launchScreenWithTransition(LegalPoliciesActivity.class)
        );
    }

    private boolean tryAcquireNavigationLock() {
        if (isNavigationLocked) {
            return false;
        }
        isNavigationLocked = true;
        return true;
    }

    private void launchScreenWithTransition(@NonNull Class<?> targetActivity) {
        if (!tryAcquireNavigationLock()) {
            return;
        }
        Intent intent = new Intent(this, targetActivity);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (UiUtils.areAnimationsEnabled(this)) {
            Bundle options = ActivityOptions.makeCustomAnimation(
                    this,
                    R.anim.walkthrough_enter,
                    R.anim.walkthrough_hold
            ).toBundle();
            startActivity(intent, options);
        } else {
            startActivity(intent);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (backPressedCallback != null) {
            backPressedCallback.setEnabled(true);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        isNavigationLocked = false;
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (!isFinishing()) {
            // Activity moved to background (Home or moveTaskToBack), not finished by Back.
            // Clearing Back flag ensures a subsequent removal from recent apps replays the launch splash.
            lastExitWasBackFinish = false;
        }
        if (!isChangingConfigurations() && splashAnimationController != null) {
            splashAnimationController.completeSplashTransition();
        }
    }

    @Override
    protected void onDestroy() {
        if (!isChangingConfigurations() && !lastExitWasBackFinish) {
            pendingTaskRelaunchSplash = true;
        }
        if (splashAnimationController != null) {
            splashAnimationController.destroy();
            splashAnimationController = null;
        }
        if (binding != null && headingGradientListener != null) {
            binding.includeHeroSection.tvHeroHeadingLine2
                    .removeOnLayoutChangeListener(headingGradientListener);
            headingGradientListener = null;
        }
        binding = null;
        super.onDestroy();
    }
}
