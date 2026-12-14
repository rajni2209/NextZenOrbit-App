package com.nextzenorbit.app.core.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Manages application-wide DayNight theme persistence and switching.
 * Defaults to Dark mode on first launch and persists user preference in SharedPreferences.
 */
public final class ThemeManager {

    private static final String PREFS_NAME = "nextzen_orbit_theme_prefs";
    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final int DEFAULT_NIGHT_MODE = AppCompatDelegate.MODE_NIGHT_YES;

    private ThemeManager() {
        // Utility class
    }

    /**
     * Restores and applies the persisted night mode before rendering an Activity.
     */
    public static void applySavedTheme(@NonNull Context context) {
        int savedMode = getSavedNightMode(context);
        if (AppCompatDelegate.getDefaultNightMode() != savedMode) {
            AppCompatDelegate.setDefaultNightMode(savedMode);
        }
    }

    /**
     * Toggles between Dark and Light mode, persists the selection, and updates AppCompatDelegate.
     */
    public static void toggleTheme(@NonNull Context context) {
        int nextMode = isDarkModeActive(context)
                ? AppCompatDelegate.MODE_NIGHT_NO
                : AppCompatDelegate.MODE_NIGHT_YES;
        saveNightMode(context, nextMode);
        if (AppCompatDelegate.getDefaultNightMode() != nextMode) {
            AppCompatDelegate.setDefaultNightMode(nextMode);
        }
    }

    /**
     * Returns true when the provided Context is currently configured for Dark mode.
     */
    public static boolean isDarkModeActive(@NonNull Context context) {
        int nightModeFlags = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Returns the persisted AppCompatDelegate night mode, defaulting to MODE_NIGHT_YES.
     */
    public static int getSavedNightMode(@NonNull Context context) {
        SharedPreferences prefs = getPreferences(context);
        int mode = prefs.getInt(KEY_NIGHT_MODE, DEFAULT_NIGHT_MODE);
        if (mode != AppCompatDelegate.MODE_NIGHT_NO && mode != AppCompatDelegate.MODE_NIGHT_YES) {
            return DEFAULT_NIGHT_MODE;
        }
        return mode;
    }

    private static void saveNightMode(@NonNull Context context, int mode) {
        getPreferences(context)
                .edit()
                .putInt(KEY_NIGHT_MODE, mode)
                .apply();
    }

    @NonNull
    private static SharedPreferences getPreferences(@NonNull Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
