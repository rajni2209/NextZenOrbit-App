package com.nextzenorbit.app.feature.application.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentVoluntaryIdentificationBinding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Stage 2, Step 1 of 2: Voluntary self-identification (Gender and Race / ethnicity).
 */
public class VoluntaryIdentificationFragment extends BaseApplicationStepFragment {

    private static final String KEY_SELECTED_GENDER = "step4_selected_gender";
    private static final String KEY_RACE_SELECTIONS = "step4_race_selections";
    private static final String OPTION_SELF_DESCRIBE = "Prefer to self-describe";
    private static final String OPTION_PREFER_NOT_TO_SAY = "Prefer not to say";

    private FragmentVoluntaryIdentificationBinding binding;
    @Nullable
    private String selectedGender;
    private boolean[] raceSelections;
    private final List<RaceOptionRow> raceRows = new ArrayList<>();

    @NonNull
    public static VoluntaryIdentificationFragment newInstance() {
        return new VoluntaryIdentificationFragment();
    }

    @Nullable
    @Override
    protected NestedScrollView getStepScrollView() {
        return binding != null ? binding.nsvStep4 : null;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentVoluntaryIdentificationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<String> raceOptions = Arrays.asList(
                getResources().getStringArray(R.array.app_race_ethnicity_options)
        );
        if (savedInstanceState != null) {
            selectedGender = savedInstanceState.getString(KEY_SELECTED_GENDER);
            boolean[] restored = savedInstanceState.getBooleanArray(KEY_RACE_SELECTIONS);
            if (restored != null && restored.length == raceOptions.size()) {
                raceSelections = restored;
            }
        }
        if (raceSelections == null || raceSelections.length != raceOptions.size()) {
            raceSelections = new boolean[raceOptions.size()];
        }

        setupLabels();
        setupGenderDropdown();
        setupInputBehaviors();
        buildRaceOptions(raceOptions);
        renderGenderSelection();
        renderRaceSelections(false);
    }

    private void setupLabels() {
        FormFieldHelper.setOptionalLabel(binding.tvLabelGender, R.string.app_label_gender);
        FormFieldHelper.setOptionalLabelWithDetail(
                binding.tvLabelRaceEthnicity,
                R.string.app_label_race_ethnicity,
                R.string.app_label_race_suffix
        );
    }

    private void setupGenderDropdown() {
        List<String> options = Arrays.asList(
                getResources().getStringArray(R.array.app_gender_options)
        );
        binding.llDropdownGender.setOnClickListener(v -> {
            FormFieldHelper.hideKeyboard(v);
            v.setActivated(true);
            BottomSheetSelectionDialog.show(
                    requireContext(),
                    getString(R.string.app_label_gender),
                    options,
                    selectedGender,
                    (index, value) -> {
                        selectedGender = value;
                        renderGenderSelection();
                    },
                    () -> {
                        if (binding != null) {
                            binding.llDropdownGender.setActivated(false);
                        }
                    }
            );
        });
    }

    private void setupInputBehaviors() {
        FormFieldHelper.attachFocusScrollAssistance(
                binding.nsvStep4,
                binding.etGenderSelfDescribe
        );
        binding.etGenderSelfDescribe.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                FormFieldHelper.hideKeyboard(v);
                v.clearFocus();
                return true;
            }
            return false;
        });
    }

    private void buildRaceOptions(@NonNull List<String> options) {
        raceRows.clear();
        binding.llRaceOptionsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (int i = 0; i < options.size(); i++) {
            final int index = i;
            final String label = options.get(i);
            View rowView = inflater.inflate(
                    R.layout.component_demographic_checkbox,
                    binding.llRaceOptionsContainer,
                    false
            );
            View boxView = rowView.findViewById(R.id.fl_checkbox_box);
            ImageView checkView = rowView.findViewById(R.id.iv_checkbox_check);
            TextView tvLabel = rowView.findViewById(R.id.tv_checkbox_label);
            tvLabel.setText(label);

            FormFieldHelper.attachCheckableAccessibility(rowView, () -> raceSelections[index]);
            rowView.setOnClickListener(v -> onRaceOptionClicked(index, options));

            binding.llRaceOptionsContainer.addView(rowView);
            raceRows.add(new RaceOptionRow(rowView, boxView, checkView));
        }
    }

    private void onRaceOptionClicked(int index, @NonNull List<String> options) {
        FormFieldHelper.hideKeyboard(binding.getRoot());
        boolean newValue = !raceSelections[index];
        String clickedLabel = options.get(index);

        if (newValue) {
            if (OPTION_PREFER_NOT_TO_SAY.equals(clickedLabel)) {
                Arrays.fill(raceSelections, false);
                raceSelections[index] = true;
            } else {
                for (int i = 0; i < options.size(); i++) {
                    if (OPTION_PREFER_NOT_TO_SAY.equals(options.get(i))) {
                        raceSelections[i] = false;
                    }
                }
                raceSelections[index] = true;
            }
        } else {
            raceSelections[index] = false;
        }
        renderRaceSelections(UiUtils.areAnimationsEnabled(requireContext()));
    }

    private void renderGenderSelection() {
        FormFieldHelper.applySelectionDisplay(
                binding.tvGenderValue,
                selectedGender,
                R.string.app_hint_choose_answer
        );
        boolean showSelfDescribe = OPTION_SELF_DESCRIBE.equals(selectedGender);
        binding.llGenderSelfDescribeContainer.setVisibility(
                showSelfDescribe ? View.VISIBLE : View.GONE
        );
        if (!showSelfDescribe && binding.etGenderSelfDescribe.hasFocus()) {
            binding.etGenderSelfDescribe.clearFocus();
            FormFieldHelper.hideKeyboard(binding.etGenderSelfDescribe);
        }
    }

    private void renderRaceSelections(boolean animate) {
        for (int i = 0; i < raceRows.size(); i++) {
            RaceOptionRow row = raceRows.get(i);
            FormFieldHelper.applyCheckboxState(
                    row.rowView,
                    row.boxView,
                    row.checkView,
                    raceSelections[i],
                    animate
            );
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_SELECTED_GENDER, selectedGender);
        if (raceSelections != null) {
            outState.putBooleanArray(KEY_RACE_SELECTIONS, raceSelections);
        }
    }

    @Override
    public void onDestroyView() {
        raceRows.clear();
        binding = null;
        super.onDestroyView();
    }

    private static final class RaceOptionRow {
        final View rowView;
        final View boxView;
        final ImageView checkView;

        RaceOptionRow(@NonNull View rowView, @NonNull View boxView, @NonNull ImageView checkView) {
            this.rowView = rowView;
            this.boxView = boxView;
            this.checkView = checkView;
        }
    }
}
