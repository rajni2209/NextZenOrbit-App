package com.nextzenorbit.app.feature.application.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.databinding.FragmentBasicInformationBinding;

import java.util.Arrays;
import java.util.List;

/**
 * Step 1 of 3: Basic &amp; personal information UI screen.
 */
public class BasicInformationFragment extends BaseApplicationStepFragment {

    private static final String KEY_SELECTED_COUNTRY = "step1_selected_country";
    private static final String KEY_PHONE_CODE_INDEX = "step1_phone_code_index";
    private static final String OPTION_OTHER_COUNTRY = "Other country";

    private FragmentBasicInformationBinding binding;
    @Nullable
    private String selectedCountry;
    private int selectedPhoneCodeIndex = 0;

    @NonNull
    public static BasicInformationFragment newInstance() {
        return new BasicInformationFragment();
    }

    @Nullable
    @Override
    protected NestedScrollView getStepScrollView() {
        return binding != null ? binding.nsvStep1 : null;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentBasicInformationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState != null) {
            selectedCountry = savedInstanceState.getString(KEY_SELECTED_COUNTRY);
            selectedPhoneCodeIndex = savedInstanceState.getInt(KEY_PHONE_CODE_INDEX, 0);
        }

        setupLabels();
        setupCountryDropdown();
        setupPhoneCodePicker();
        setupInputBehaviors();
        renderCountrySelection();
        renderPhoneCodeSelection();
    }

    private void setupLabels() {
        FormFieldHelper.setRequiredLabel(binding.tvLabelCountry, R.string.app_label_country);
        FormFieldHelper.setRequiredLabel(binding.tvLabelOtherCountry, R.string.app_label_other_country);
        FormFieldHelper.setRequiredLabel(binding.tvLabelFullName, R.string.app_label_full_name);
        FormFieldHelper.setRequiredLabel(binding.tvLabelEmail, R.string.app_label_email);
        FormFieldHelper.setRequiredLabel(binding.tvLabelPhone, R.string.app_label_phone);
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelCurrentLocation,
                R.string.app_label_current_location
        );
    }

    private void setupCountryDropdown() {
        List<String> countries = Arrays.asList(
                getResources().getStringArray(R.array.app_countries)
        );
        binding.llDropdownCountry.setOnClickListener(v -> {
            FormFieldHelper.hideKeyboard(v);
            v.setActivated(true);
            BottomSheetSelectionDialog.show(
                    requireContext(),
                    getString(R.string.app_label_country),
                    countries,
                    selectedCountry,
                    (index, value) -> {
                        selectedCountry = value;
                        renderCountrySelection();
                    },
                    () -> {
                        if (binding != null) {
                            binding.llDropdownCountry.setActivated(false);
                        }
                    }
            );
        });
    }

    private void setupPhoneCodePicker() {
        List<CountryPhoneCode> allCodes = CountryPhoneCode.getAll();
        List<String> displayOptions = CountryPhoneCode.getDisplayOptions();

        binding.llPhoneCodeTrigger.setOnClickListener(v -> {
            FormFieldHelper.hideKeyboard(v);
            binding.llPhoneContainer.setActivated(true);
            String currentOption = allCodes.get(
                    Math.max(0, Math.min(allCodes.size() - 1, selectedPhoneCodeIndex))
            ).toDisplayOption();

            BottomSheetSelectionDialog.show(
                    requireContext(),
                    getString(R.string.app_sheet_country_code_title),
                    displayOptions,
                    currentOption,
                    (index, value) -> {
                        selectedPhoneCodeIndex = index;
                        renderPhoneCodeSelection();
                    },
                    () -> {
                        if (binding != null) {
                            binding.llPhoneContainer.setActivated(
                                    binding.etPhoneNumber.hasFocus()
                            );
                        }
                    }
            );
        });
    }

    private void setupInputBehaviors() {
        FormFieldHelper.attachFocusScrollAssistance(
                binding.nsvStep1,
                binding.etOtherCountry,
                binding.etFullName,
                binding.etEmail,
                binding.etCurrentLocation
        );
        FormFieldHelper.attachContainerFocusAndScroll(
                binding.nsvStep1,
                binding.llPhoneContainer,
                binding.etPhoneNumber
        );

        binding.etCurrentLocation.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                FormFieldHelper.hideKeyboard(v);
                v.clearFocus();
                return true;
            }
            return false;
        });
    }

    private void renderCountrySelection() {
        FormFieldHelper.applySelectionDisplay(
                binding.tvCountryValue,
                selectedCountry,
                R.string.app_hint_choose_country
        );
        boolean showOther = OPTION_OTHER_COUNTRY.equals(selectedCountry);
        binding.llOtherCountryContainer.setVisibility(showOther ? View.VISIBLE : View.GONE);
    }

    private void renderPhoneCodeSelection() {
        List<CountryPhoneCode> allCodes = CountryPhoneCode.getAll();
        int safeIndex = Math.max(0, Math.min(allCodes.size() - 1, selectedPhoneCodeIndex));
        CountryPhoneCode code = allCodes.get(safeIndex);
        binding.tvPhoneFlag.setText(code.getFlagEmoji());
        binding.tvPhoneDialCode.setText(code.getDialCode());
        binding.llPhoneCodeTrigger.setContentDescription(
                getString(R.string.cd_phone_country_code, code.getCountryName() + " " + code.getDialCode())
        );
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_SELECTED_COUNTRY, selectedCountry);
        outState.putInt(KEY_PHONE_CODE_INDEX, selectedPhoneCodeIndex);
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
