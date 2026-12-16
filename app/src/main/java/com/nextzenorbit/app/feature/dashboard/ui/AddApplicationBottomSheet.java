package com.nextzenorbit.app.feature.dashboard.ui;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.BottomSheetAddApplicationBinding;
import com.nextzenorbit.app.feature.application.ui.BottomSheetSelectionDialog;
import com.nextzenorbit.app.feature.dashboard.model.ApplicationModel;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * BottomSheetDialogFragment for entering or editing a job application with required company/position validation,
 * status dropdown, and native Android date picker.
 */
public class AddApplicationBottomSheet extends BottomSheetDialogFragment {

    private static final float PRESS_SCALE = 0.96f;

    public interface OnApplicationAddedListener {
        void onApplicationAdded(@NonNull ApplicationModel application);
    }

    private static final List<String> STATUS_OPTIONS = Arrays.asList("Applied", "Screening", "Interview", "Offer");

    @Nullable
    private BottomSheetAddApplicationBinding binding;
    @Nullable
    private OnApplicationAddedListener listener;
    @Nullable
    private ApplicationModel applicationToEdit;

    private String selectedStatus = "Applied";
    @Nullable
    private String selectedFollowUpDateFormatted;

    public void setOnApplicationAddedListener(@Nullable OnApplicationAddedListener listener) {
        this.listener = listener;
    }

    public void setApplicationToEdit(@Nullable ApplicationModel applicationToEdit) {
        this.applicationToEdit = applicationToEdit;
    }

    @Override
    public int getTheme() {
        return R.style.ThemeOverlay_NextZenOrbit_BottomSheetDialog;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = BottomSheetAddApplicationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupCloseAndCancel();
        setupStatusDropdown();
        setupDatePicker();
        setupValidation();
        setupAddButton();
        populateFormIfEditing();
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
            }
        }
    }

    private void populateFormIfEditing() {
        if (binding == null || applicationToEdit == null) {
            return;
        }
        binding.tvSheetTitle.setText("Edit Application");
        binding.tvSheetBtnAddText.setText("Save Changes");

        binding.etSheetCompany.setText(applicationToEdit.getCompany());
        binding.etSheetPosition.setText(applicationToEdit.getPosition());
        if (applicationToEdit.getJobUrl() != null) {
            binding.etSheetJobUrl.setText(applicationToEdit.getJobUrl());
        }
        selectedStatus = applicationToEdit.getStatus();
        binding.tvSheetSelectedStatus.setText(selectedStatus);

        if (applicationToEdit.getFollowUpDate() != null) {
            selectedFollowUpDateFormatted = applicationToEdit.getFollowUpDate();
            binding.tvSheetSelectedDate.setText(selectedFollowUpDateFormatted);
        }
        if (applicationToEdit.getNotes() != null) {
            binding.etSheetNotes.setText(applicationToEdit.getNotes());
        }
        validateForm();
    }

    private void setupCloseAndCancel() {
        if (binding == null) {
            return;
        }
        binding.btnSheetClose.setOnClickListener(v -> dismiss());
        View btnCancel = binding.btnSheetCancel;
        UiUtils.attachPressScaleFeedback(btnCancel, PRESS_SCALE);
        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void setupStatusDropdown() {
        if (binding == null) {
            return;
        }
        View flStatus = binding.flSheetSelectStatus;
        UiUtils.attachPressScaleFeedback(flStatus, PRESS_SCALE);
        flStatus.setOnClickListener(v -> {
            Context context = getContext();
            if (context == null || binding == null) {
                return;
            }
            BottomSheetSelectionDialog.show(
                    context,
                    getString(R.string.app_sheet_label_status),
                    STATUS_OPTIONS,
                    selectedStatus,
                    (index, value) -> {
                        if (binding == null) {
                            return;
                        }
                        selectedStatus = value;
                        binding.tvSheetSelectedStatus.setText(value);
                    },
                    null
            );
        });
    }

    private void setupDatePicker() {
        if (binding == null) {
            return;
        }
        View flDate = binding.flSheetSelectFollowUpDate;
        UiUtils.attachPressScaleFeedback(flDate, PRESS_SCALE);
        flDate.setOnClickListener(v -> {
            Context context = getContext();
            if (context == null || binding == null) {
                return;
            }
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(
                    context,
                    (view, year, month, dayOfMonth) -> {
                        if (binding == null) {
                            return;
                        }
                        Calendar selectedCal = Calendar.getInstance();
                        selectedCal.set(year, month, dayOfMonth);

                        SimpleDateFormat displayFmt = new SimpleDateFormat("d MMM", Locale.US);
                        selectedFollowUpDateFormatted = displayFmt.format(selectedCal.getTime());
                        binding.tvSheetSelectedDate.setText(selectedFollowUpDateFormatted);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            dialog.show();
        });
    }

    private void setupValidation() {
        if (binding == null) {
            return;
        }
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Unused
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Unused
            }

            @Override
            public void afterTextChanged(Editable s) {
                validateForm();
            }
        };

        binding.etSheetCompany.addTextChangedListener(watcher);
        binding.etSheetPosition.addTextChangedListener(watcher);
    }

    private void validateForm() {
        if (binding == null) {
            return;
        }
        String company = binding.etSheetCompany.getText() != null ? binding.etSheetCompany.getText().toString().trim() : "";
        String position = binding.etSheetPosition.getText() != null ? binding.etSheetPosition.getText().toString().trim() : "";

        boolean isValid = !company.isEmpty() && !position.isEmpty();
        View btnAdd = binding.btnSheetAdd;
        btnAdd.setEnabled(isValid);
        btnAdd.setClickable(isValid);
        btnAdd.setFocusable(isValid);
        btnAdd.setAlpha(isValid ? 1.0f : 0.5f);
    }

    private void setupAddButton() {
        if (binding == null) {
            return;
        }
        View btnAdd = binding.btnSheetAdd;
        UiUtils.attachPressScaleFeedback(btnAdd, PRESS_SCALE);
        btnAdd.setOnClickListener(v -> {
            if (binding == null) {
                return;
            }
            String company = binding.etSheetCompany.getText() != null ? binding.etSheetCompany.getText().toString().trim() : "";
            String position = binding.etSheetPosition.getText() != null ? binding.etSheetPosition.getText().toString().trim() : "";
            String jobUrl = binding.etSheetJobUrl.getText() != null ? binding.etSheetJobUrl.getText().toString().trim() : "";
            String notes = binding.etSheetNotes.getText() != null ? binding.etSheetNotes.getText().toString().trim() : "";

            if (company.isEmpty() || position.isEmpty()) {
                return;
            }

            if (applicationToEdit != null) {
                applicationToEdit.setCompany(company);
                applicationToEdit.setPosition(position);
                applicationToEdit.setStatus(selectedStatus);
                applicationToEdit.setJobUrl(jobUrl.isEmpty() ? null : jobUrl);
                applicationToEdit.setFollowUpDate(selectedFollowUpDateFormatted);
                applicationToEdit.setNotes(notes.isEmpty() ? null : notes);

                if (listener != null) {
                    listener.onApplicationAdded(applicationToEdit);
                }
            } else {
                SimpleDateFormat todayFmt = new SimpleDateFormat("d MMM", Locale.US);
                String appliedDateStr = todayFmt.format(Calendar.getInstance().getTime());

                ApplicationModel app = new ApplicationModel(
                        UUID.randomUUID().toString(),
                        company,
                        position,
                        selectedStatus,
                        appliedDateStr,
                        jobUrl.isEmpty() ? null : jobUrl,
                        selectedFollowUpDateFormatted,
                        notes.isEmpty() ? null : notes
                );

                if (listener != null) {
                    listener.onApplicationAdded(app);
                }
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
