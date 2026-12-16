package com.nextzenorbit.app.feature.dashboard.ui;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.DialogSettingsConfirmationBinding;

/**
 * Reusable centered DialogFragment displaying confirmation popups for Sign Out, Delete Account,
 * Delete Offer, and Delete Application with transparent window backgrounds and scale animations.
 */
public class SettingsConfirmationDialog extends DialogFragment {

    private static final String ARG_ACTION_TYPE = "arg_action_type";
    private static final float PRESS_SCALE = 0.96f;

    public static final int TYPE_SIGN_OUT = 1;
    public static final int TYPE_DELETE_ACCOUNT = 2;
    public static final int TYPE_DELETE_OFFER = 3;
    public static final int TYPE_DELETE_APPLICATION = 4;

    @Nullable
    private DialogSettingsConfirmationBinding binding;
    private int actionType = TYPE_SIGN_OUT;
    @Nullable
    private Runnable onConfirmRunnable;

    public static SettingsConfirmationDialog newInstanceForSignOut() {
        SettingsConfirmationDialog fragment = new SettingsConfirmationDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_ACTION_TYPE, TYPE_SIGN_OUT);
        fragment.setArguments(args);
        return fragment;
    }

    public static SettingsConfirmationDialog newInstanceForDeleteAccount() {
        SettingsConfirmationDialog fragment = new SettingsConfirmationDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_ACTION_TYPE, TYPE_DELETE_ACCOUNT);
        fragment.setArguments(args);
        return fragment;
    }

    public static SettingsConfirmationDialog newInstanceForDeleteOffer(@NonNull Runnable onConfirm) {
        SettingsConfirmationDialog fragment = new SettingsConfirmationDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_ACTION_TYPE, TYPE_DELETE_OFFER);
        fragment.setArguments(args);
        fragment.setOnConfirmRunnable(onConfirm);
        return fragment;
    }

    public static SettingsConfirmationDialog newInstanceForDeleteApplication(@NonNull Runnable onConfirm) {
        SettingsConfirmationDialog fragment = new SettingsConfirmationDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_ACTION_TYPE, TYPE_DELETE_APPLICATION);
        fragment.setArguments(args);
        fragment.setOnConfirmRunnable(onConfirm);
        return fragment;
    }

    public void setOnConfirmRunnable(@Nullable Runnable onConfirmRunnable) {
        this.onConfirmRunnable = onConfirmRunnable;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            actionType = getArguments().getInt(ARG_ACTION_TYPE, TYPE_SIGN_OUT);
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        Window window = dialog.getWindow();
        if (window != null) {
            window.requestFeature(Window.FEATURE_NO_TITLE);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.6f);
            window.setWindowAnimations(R.style.ThemeOverlay_NextZenOrbit_DialogAnimation);
        }
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = DialogSettingsConfirmationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupContent();
        setupButtons();
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            int displayWidth = getResources().getDisplayMetrics().widthPixels;
            int maxDialogWidth = UiUtils.dpToPxInt(requireContext(), 360);
            int targetWidth = Math.min(Math.round(displayWidth * 0.88f), maxDialogWidth);

            dialog.getWindow().setLayout(targetWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void setupContent() {
        if (binding == null) {
            return;
        }

        if (actionType == TYPE_DELETE_ACCOUNT) {
            binding.flDialogIconContainer.setBackgroundResource(R.drawable.bg_destructive_icon);
            binding.ivDialogIcon.setImageResource(R.drawable.ic_close);
            binding.ivDialogIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.status_error));

            binding.tvDialogTitle.setText("Delete Account");
            binding.tvDialogTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_error));

            binding.tvDialogDescription.setText("Are you sure you want to delete your account?");
            binding.tvDialogWarning.setVisibility(View.VISIBLE);
            binding.tvDialogWarning.setText("This action is permanent and cannot be undone.");

            binding.btnDialogConfirm.setBackgroundResource(R.drawable.bg_destructive_button);
            binding.tvDialogConfirmText.setText("Delete");

        } else if (actionType == TYPE_DELETE_OFFER) {
            binding.flDialogIconContainer.setBackgroundResource(R.drawable.bg_destructive_icon);
            binding.ivDialogIcon.setImageResource(R.drawable.ic_close);
            binding.ivDialogIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.status_error));

            binding.tvDialogTitle.setText("Delete Offer");
            binding.tvDialogTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_error));

            binding.tvDialogDescription.setText("Are you sure you want to delete this offer?");
            binding.tvDialogWarning.setVisibility(View.GONE);

            binding.btnDialogConfirm.setBackgroundResource(R.drawable.bg_destructive_button);
            binding.tvDialogConfirmText.setText("Delete");

        } else if (actionType == TYPE_DELETE_APPLICATION) {
            binding.flDialogIconContainer.setBackgroundResource(R.drawable.bg_destructive_icon);
            binding.ivDialogIcon.setImageResource(R.drawable.ic_close);
            binding.ivDialogIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.status_error));

            binding.tvDialogTitle.setText("Delete Application");
            binding.tvDialogTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_error));

            binding.tvDialogDescription.setText("Are you sure you want to delete this application?");
            binding.tvDialogWarning.setVisibility(View.GONE);

            binding.btnDialogConfirm.setBackgroundResource(R.drawable.bg_destructive_button);
            binding.tvDialogConfirmText.setText("Delete");

        } else {
            binding.flDialogIconContainer.setBackgroundResource(R.drawable.bg_dashboard_qa_analyzer_icon);
            binding.ivDialogIcon.setImageResource(R.drawable.ic_close);
            binding.ivDialogIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.brand_secondary));

            binding.tvDialogTitle.setText("Sign Out");
            binding.tvDialogTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.home_text_primary));

            binding.tvDialogDescription.setText("Are you sure you want to sign out of your account?");
            binding.tvDialogWarning.setVisibility(View.GONE);

            binding.btnDialogConfirm.setBackgroundResource(R.drawable.bg_primary_button);
            binding.tvDialogConfirmText.setText("Sign Out");
        }
    }

    private void setupButtons() {
        if (binding == null) {
            return;
        }

        View btnCancel = binding.btnDialogCancel;
        View btnConfirm = binding.btnDialogConfirm;

        UiUtils.attachPressScaleFeedback(btnCancel, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(btnConfirm, PRESS_SCALE);

        btnCancel.setOnClickListener(v -> dismiss());
        btnConfirm.setOnClickListener(v -> {
            if (onConfirmRunnable != null) {
                onConfirmRunnable.run();
            }
            dismiss();
        });
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
