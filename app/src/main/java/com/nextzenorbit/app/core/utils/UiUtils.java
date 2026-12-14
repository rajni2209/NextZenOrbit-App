package com.nextzenorbit.app.core.utils;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

/**
 * Shared UI helpers for edge-to-edge system bar styling, system animation checks,
 * press-scale touch feedback, and reusable motion interpolators.
 */
public final class UiUtils {

    /**
     * Shared ease-out interpolator reused across screen and card entrance animations.
     */
    public static final Interpolator DECELERATE_INTERPOLATOR = new DecelerateInterpolator();

    /**
     * Shared ease-in-out interpolator for bottom navigation sliding selection indicator.
     */
    public static final Interpolator EASE_IN_OUT_INTERPOLATOR = new FastOutSlowInInterpolator();

    private static final long PRESS_ANIM_MS = 100L;

    private UiUtils() {
        // Utility class
    }

    /**
     * Converts dp density-independent pixels to raw screen pixels.
     */
    public static float dpToPx(@NonNull Context context, float dp) {
        return dp * context.getResources().getDisplayMetrics().density;
    }

    /**
     * Converts dp density-independent pixels to rounded raw screen pixels.
     */
    public static int dpToPxInt(@NonNull Context context, float dp) {
        return Math.round(dpToPx(context, dp));
    }

    /**
     * Enables transparent edge-to-edge system bars and configures light/dark bar icon contrast
     * to match the active {@link ThemeManager} mode.
     */
    public static void configureEdgeToEdge(
            @NonNull AppCompatActivity activity,
            @NonNull View rootView
    ) {
        EdgeToEdge.enable(
                activity,
                SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                        resources -> ThemeManager.isDarkModeActive(activity)
                ),
                SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                        resources -> ThemeManager.isDarkModeActive(activity)
                )
        );
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);

        boolean isDarkMode = ThemeManager.isDarkModeActive(activity);
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(activity.getWindow(), rootView);
        controller.setAppearanceLightStatusBars(!isDarkMode);
        controller.setAppearanceLightNavigationBars(!isDarkMode);
    }

    /**
     * Returns true when system animator duration scale and framework animators are enabled.
     */
    public static boolean areAnimationsEnabled(@NonNull Context context) {
        float scale = Settings.Global.getFloat(
                context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
        );
        if (scale <= 0f) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return ValueAnimator.areAnimatorsEnabled();
        }
        return true;
    }

    /**
     * Attaches lightweight scale-down touch feedback when {@code target} is enabled.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void attachPressScaleFeedback(@NonNull View target, float pressedScale) {
        target.setOnTouchListener((v, event) -> {
            if (!v.isEnabled()) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(pressedScale)
                            .scaleY(pressedScale)
                            .setDuration(PRESS_ANIM_MS)
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(PRESS_ANIM_MS)
                            .start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }
}
