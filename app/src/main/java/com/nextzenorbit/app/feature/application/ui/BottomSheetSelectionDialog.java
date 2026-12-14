package com.nextzenorbit.app.feature.application.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.nextzenorbit.app.R;

import java.util.List;

/**
 * Reusable theme-aware Material bottom sheet for single-option selection in dropdown fields
 * and the phone country code picker.
 */
public final class BottomSheetSelectionDialog {

    public interface OnOptionSelectedListener {
        void onOptionSelected(int index, @NonNull String value);
    }

    private BottomSheetSelectionDialog() {
        // Utility class
    }

    public static void show(
            @NonNull Context context,
            @NonNull String title,
            @NonNull List<String> options,
            @Nullable String currentSelection,
            @NonNull OnOptionSelectedListener onSelected,
            @Nullable Runnable onDismissed
    ) {
        BottomSheetDialog dialog = new BottomSheetDialog(
                context,
                R.style.ThemeOverlay_NextZenOrbit_BottomSheet
        );

        LayoutInflater inflater = LayoutInflater.from(context);
        View sheetView = inflater.inflate(R.layout.dialog_selection_bottom_sheet, null, false);
        TextView tvTitle = sheetView.findViewById(R.id.tv_sheet_title);
        LinearLayout llOptions = sheetView.findViewById(R.id.ll_sheet_options);

        tvTitle.setText(title);

        for (int i = 0; i < options.size(); i++) {
            final int index = i;
            final String option = options.get(i);
            boolean isSelected = option.equals(currentSelection);

            View itemView = inflater.inflate(R.layout.item_selection_option, llOptions, false);
            TextView tvLabel = itemView.findViewById(R.id.tv_option_label);
            ImageView ivSelected = itemView.findViewById(R.id.iv_option_selected);

            tvLabel.setText(option);
            tvLabel.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
            itemView.setSelected(isSelected);
            ivSelected.setVisibility(isSelected ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> {
                onSelected.onOptionSelected(index, option);
                dialog.dismiss();
            });
            llOptions.addView(itemView);
        }

        dialog.setContentView(sheetView);
        dialog.getBehavior().setSkipCollapsed(true);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        if (onDismissed != null) {
            dialog.setOnDismissListener(d -> onDismissed.run());
        }
        dialog.show();
    }
}
