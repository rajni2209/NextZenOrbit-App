package com.nextzenorbit.app.feature.dashboard.ui;

import android.app.Dialog;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.databinding.BottomSheetNotificationsBinding;

/**
 * Modal BottomSheetDialogFragment displaying a clean Notifications popup with background blur
 * and dimming over the currently active Dashboard screen.
 */
public class NotificationsBottomSheet extends BottomSheetDialogFragment {

    @Nullable
    private BottomSheetNotificationsBinding binding;

    @Override
    public int getTheme() {
        return R.style.ThemeOverlay_NextZenOrbit_BottomSheetDialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        Window window = dialog.getWindow();
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.5f);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                window.getAttributes().setBlurBehindRadius(35);
            }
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
        binding = BottomSheetNotificationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog instanceof BottomSheetDialog) {
            BottomSheetDialog bsDialog = (BottomSheetDialog) dialog;
            int pkgResId = getResources().getIdentifier("design_bottom_sheet", "id", requireContext().getPackageName());
            int resId = pkgResId != 0 ? pkgResId : getResources().getIdentifier("design_bottom_sheet", "id", "com.google.android.material");
            View bottomSheet = resId != 0 ? bsDialog.findViewById(resId) : null;
            if (bottomSheet != null) {
                bottomSheet.setBackground(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
                int displayHeight = getResources().getDisplayMetrics().heightPixels;
                int targetHeight = Math.round(displayHeight * 0.75f);

                ViewGroup.LayoutParams params = bottomSheet.getLayoutParams();
                if (params != null) {
                    params.height = targetHeight;
                    bottomSheet.setLayoutParams(params);
                }

                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        }
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
