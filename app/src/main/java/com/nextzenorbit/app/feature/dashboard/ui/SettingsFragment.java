package com.nextzenorbit.app.feature.dashboard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.ThemeManager;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentSettingsBinding;

/**
 * Settings Fragment displaying Account details with copy actions, functional Dark Mode theme switcher,
 * and UI placeholders for Password, Session, and Danger Zone.
 */
public class SettingsFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;

    @Nullable
    private FragmentSettingsBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupAccountSection();
        setupAppearanceSection();
        setupLegalSection();
        setupActionButtons();
    }

    /**
     * Smoothly scrolls the settings content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvSettingsContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llSettingsIntro;
        final View contentView = binding.llSettingsScrollContent;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llSettingsRoot, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            introView.setPaddingRelative(
                    baseStart + sysInsets.left,
                    UiUtils.dpToPxInt(requireContext(), 12),
                    baseEnd + sysInsets.right,
                    UiUtils.dpToPxInt(requireContext(), 8)
            );
            contentView.setPaddingRelative(
                    contentView.getPaddingStart(),
                    contentView.getPaddingTop(),
                    contentView.getPaddingEnd(),
                    sysInsets.bottom + UiUtils.dpToPxInt(requireContext(), 24)
            );
            return windowInsets;
        });

        binding.llSettingsRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llSettingsRoot);
            }
        });
    }

    private void setupAccountSection() {
        if (binding == null) {
            return;
        }

        binding.includeSettingsAccount.btnCopyEmail.setOnClickListener(v -> {
            String email = getString(R.string.settings_value_email);
            copyToClipboard("Email Address", email);
            showSnackbar(getString(R.string.settings_msg_copied_email));
        });

        binding.includeSettingsAccount.btnCopyUserId.setOnClickListener(v -> {
            String userId = getString(R.string.settings_value_user_id);
            copyToClipboard("User ID", userId);
            showSnackbar(getString(R.string.settings_msg_copied_user_id));
        });
    }

    private void setupAppearanceSection() {
        if (binding == null) {
            return;
        }

        Context context = getContext();
        if (context == null) {
            return;
        }

        boolean isDark = ThemeManager.isDarkModeActive(context);
        updateThemeToggleUi(isDark);

        UiUtils.attachPressScaleFeedback(binding.includeSettingsAppearance.flThemeSwitchToggle, PRESS_SCALE);
        binding.includeSettingsAppearance.flThemeSwitchToggle.setOnClickListener(v -> {
            if (getActivity() != null) {
                ThemeManager.toggleTheme(getActivity());
            }
        });
    }

    private void updateThemeToggleUi(boolean isDark) {
        if (binding == null) {
            return;
        }
        Context context = getContext();
        if (context == null) {
            return;
        }

        View track = binding.includeSettingsAppearance.vSwitchTrack;
        View thumb = binding.includeSettingsAppearance.flSwitchThumb;
        android.widget.ImageView icon = binding.includeSettingsAppearance.ivSwitchIcon;

        track.setSelected(isDark);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) thumb.getLayoutParams();
        if (params != null) {
            params.gravity = Gravity.CENTER_VERTICAL | (isDark ? Gravity.END : Gravity.START);
            int margin = UiUtils.dpToPxInt(context, 3);
            params.setMargins(isDark ? 0 : margin, 0, isDark ? margin : 0, 0);
            thumb.setLayoutParams(params);
        }

        icon.setImageResource(isDark ? R.drawable.ic_moon : R.drawable.ic_sun);
    }

    private void setupLegalSection() {
        if (binding == null) {
            return;
        }
        View legalRow = binding.includeSettingsLegal.rlSettingsLegalRow;
        UiUtils.attachPressScaleFeedback(legalRow, PRESS_SCALE);
        legalRow.setOnClickListener(v -> {
            Context context = getContext();
            if (context == null) {
                return;
            }
            com.nextzenorbit.app.feature.legal.ui.LegalPoliciesActivity.start(context);
        });
    }

    private void setupActionButtons() {
        if (binding == null) {
            return;
        }

        View btnChangePassword = binding.includeSettingsPassword.btnChangePassword;
        View btnSignOut = binding.includeSettingsSession.btnSignOut;
        View btnDeleteAccount = binding.includeSettingsDangerZone.btnDeleteAccount;

        UiUtils.attachPressScaleFeedback(btnChangePassword, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(btnSignOut, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(btnDeleteAccount, PRESS_SCALE);

        btnChangePassword.setOnClickListener(v -> {
            // Future Password Change screen navigation
        });
        btnSignOut.setOnClickListener(v -> {
            SettingsConfirmationDialog dialog = SettingsConfirmationDialog.newInstanceForSignOut();
            dialog.show(getChildFragmentManager(), "sign_out_confirmation_dialog");
        });
        btnDeleteAccount.setOnClickListener(v -> {
            SettingsConfirmationDialog dialog = SettingsConfirmationDialog.newInstanceForDeleteAccount();
            dialog.show(getChildFragmentManager(), "delete_account_confirmation_dialog");
        });
    }

    private void copyToClipboard(@NonNull String label, @NonNull String text) {
        Context context = getContext();
        if (context == null) {
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText(label, text);
            clipboard.setPrimaryClip(clip);
        }
    }

    private void showSnackbar(@NonNull String message) {
        if (binding == null) {
            return;
        }
        Snackbar.make(binding.llSettingsRoot, message, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
