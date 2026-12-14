package com.nextzenorbit.app.feature.application.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.databinding.FragmentProfessionalInformationBinding;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Step 2 of 3: Professional experience &amp; preferences UI screen.
 */
public class ProfessionalInformationFragment extends BaseApplicationStepFragment {

    private static final String KEY_YEARS_EXPERIENCE = "step2_years_experience";
    private static final String KEY_WORK_ARRANGEMENT = "step2_work_arrangement";
    private static final String KEY_NOTICE_PERIOD = "step2_notice_period";
    private static final String KEY_START_DATE_MILLIS = "step2_start_date_millis";
    private static final String TAG_DATE_PICKER = "tag_preferred_start_date_picker";

    private FragmentProfessionalInformationBinding binding;
    @Nullable
    private String selectedYearsExperience;
    @Nullable
    private String selectedWorkArrangement;
    @Nullable
    private String selectedNoticePeriod;
    @Nullable
    private Long selectedStartDateMillis;

    @NonNull
    public static ProfessionalInformationFragment newInstance() {
        return new ProfessionalInformationFragment();
    }

    @Nullable
    @Override
    protected NestedScrollView getStepScrollView() {
        return binding != null ? binding.nsvStep2 : null;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentProfessionalInformationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState != null) {
            selectedYearsExperience = savedInstanceState.getString(KEY_YEARS_EXPERIENCE);
            selectedWorkArrangement = savedInstanceState.getString(KEY_WORK_ARRANGEMENT);
            selectedNoticePeriod = savedInstanceState.getString(KEY_NOTICE_PERIOD);
            if (savedInstanceState.containsKey(KEY_START_DATE_MILLIS)) {
                selectedStartDateMillis = savedInstanceState.getLong(KEY_START_DATE_MILLIS);
            }
        }

        setupLabels();
        setupDropdowns();
        setupDatePicker();
        setupInputBehaviors();
        restoreExistingDatePickerListeners();

        renderDropdownDisplays();
        renderSelectedDate();
    }

    private void setupLabels() {
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelCurrentCompany,
                R.string.app_label_current_company
        );
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelCurrentTitle,
                R.string.app_label_current_title
        );
        FormFieldHelper.setRequiredLabel(
                binding.tvLabelYearsExperience,
                R.string.app_label_years_experience
        );
        FormFieldHelper.setRequiredLabel(
                binding.tvLabelTargetRole,
                R.string.app_label_target_role
        );
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelPreferredLocation,
                R.string.app_label_preferred_location
        );
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelWorkArrangement,
                R.string.app_label_work_arrangement
        );
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelNoticePeriod,
                R.string.app_label_notice_period
        );
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelExpectedSalary,
                R.string.app_label_expected_salary
        );
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelPreferredStartDate,
                R.string.app_label_preferred_start_date
        );
    }

    private void setupDropdowns() {
        binding.llDropdownYearsExperience.setOnClickListener(v ->
                openDropdown(
                        v,
                        R.string.app_label_years_experience,
                        R.array.app_years_experience,
                        selectedYearsExperience,
                        value -> {
                            selectedYearsExperience = value;
                            renderDropdownDisplays();
                        }
                )
        );

        binding.llDropdownWorkArrangement.setOnClickListener(v ->
                openDropdown(
                        v,
                        R.string.app_label_work_arrangement,
                        R.array.app_work_arrangements,
                        selectedWorkArrangement,
                        value -> {
                            selectedWorkArrangement = value;
                            renderDropdownDisplays();
                        }
                )
        );

        binding.llDropdownNoticePeriod.setOnClickListener(v ->
                openDropdown(
                        v,
                        R.string.app_label_notice_period,
                        R.array.app_notice_periods,
                        selectedNoticePeriod,
                        value -> {
                            selectedNoticePeriod = value;
                            renderDropdownDisplays();
                        }
                )
        );
    }

    private void openDropdown(
            @NonNull View triggerView,
            @StringRes int titleRes,
            int arrayRes,
            @Nullable String currentSelection,
            @NonNull ValueCallback callback
    ) {
        FormFieldHelper.hideKeyboard(triggerView);
        triggerView.setActivated(true);
        List<String> options = Arrays.asList(getResources().getStringArray(arrayRes));
        BottomSheetSelectionDialog.show(
                requireContext(),
                getString(titleRes),
                options,
                currentSelection,
                (index, value) -> callback.onValue(value),
                () -> triggerView.setActivated(false)
        );
    }

    private void setupDatePicker() {
        binding.llDatePickerStartDate.setOnClickListener(v -> {
            FormFieldHelper.hideKeyboard(v);
            if (getParentFragmentManager().findFragmentByTag(TAG_DATE_PICKER) != null) {
                return;
            }
            v.setActivated(true);

            MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker()
                    .setTitleText(R.string.app_date_picker_title);
            if (selectedStartDateMillis != null) {
                builder.setSelection(selectedStartDateMillis);
            }
            MaterialDatePicker<Long> picker = builder.build();
            attachDatePickerListeners(picker);
            picker.show(getParentFragmentManager(), TAG_DATE_PICKER);
        });
    }

    @SuppressWarnings("unchecked")
    private void restoreExistingDatePickerListeners() {
        if (getParentFragmentManager().findFragmentByTag(TAG_DATE_PICKER) instanceof MaterialDatePicker<?>) {
            MaterialDatePicker<Long> existing = (MaterialDatePicker<Long>)
                    getParentFragmentManager().findFragmentByTag(TAG_DATE_PICKER);
            if (existing != null) {
                attachDatePickerListeners(existing);
            }
        }
    }

    private void attachDatePickerListeners(@NonNull MaterialDatePicker<Long> picker) {
        picker.addOnPositiveButtonClickListener(selection -> {
            selectedStartDateMillis = selection;
            if (binding != null) {
                renderSelectedDate();
            }
        });
        picker.addOnDismissListener(dialog -> {
            if (binding != null) {
                binding.llDatePickerStartDate.setActivated(false);
            }
        });
    }

    private void setupInputBehaviors() {
        FormFieldHelper.attachFocusScrollAssistance(
                binding.nsvStep2,
                binding.etCurrentCompany,
                binding.etCurrentTitle,
                binding.etTargetRole,
                binding.etPreferredLocation
        );
        FormFieldHelper.attachContainerFocusAndScroll(
                binding.nsvStep2,
                binding.llSalaryContainer,
                binding.etExpectedSalary
        );

        TextView.OnEditorActionListener doneListener = (v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                FormFieldHelper.hideKeyboard(v);
                v.clearFocus();
                return true;
            }
            return false;
        };
        binding.etPreferredLocation.setOnEditorActionListener(doneListener);
        binding.etExpectedSalary.setOnEditorActionListener(doneListener);
    }

    private void renderDropdownDisplays() {
        FormFieldHelper.applySelectionDisplay(
                binding.tvYearsExperienceValue,
                selectedYearsExperience,
                R.string.app_hint_choose_answer
        );
        FormFieldHelper.applySelectionDisplay(
                binding.tvWorkArrangementValue,
                selectedWorkArrangement,
                R.string.app_hint_choose_answer
        );
        FormFieldHelper.applySelectionDisplay(
                binding.tvNoticePeriodValue,
                selectedNoticePeriod,
                R.string.app_hint_choose_answer
        );
    }

    private void renderSelectedDate() {
        String formatted = null;
        if (selectedStartDateMillis != null) {
            SimpleDateFormat formatter = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
            formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
            formatted = formatter.format(new Date(selectedStartDateMillis));
        }
        FormFieldHelper.applySelectionDisplay(
                binding.tvStartDateValue,
                formatted,
                R.string.app_hint_select_date
        );
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_YEARS_EXPERIENCE, selectedYearsExperience);
        outState.putString(KEY_WORK_ARRANGEMENT, selectedWorkArrangement);
        outState.putString(KEY_NOTICE_PERIOD, selectedNoticePeriod);
        if (selectedStartDateMillis != null) {
            outState.putLong(KEY_START_DATE_MILLIS, selectedStartDateMillis);
        }
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }

    private interface ValueCallback {
        void onValue(@NonNull String value);
    }
}
