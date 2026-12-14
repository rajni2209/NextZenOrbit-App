package com.nextzenorbit.app.feature.application.ui;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.ArrayRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentConsentCheckboxBinding;
import com.nextzenorbit.app.databinding.FragmentApplicationConsentBinding;

import java.util.Arrays;
import java.util.List;

/**
 * Stage 2, Step 2 of 2: Disability status, protected veteran status, and consent declarations.
 */
public class ApplicationConsentFragment extends BaseApplicationStepFragment {

    public interface OnConsentStateChangedListener {
        void onConsentStateChanged(boolean allRequiredConsentsAccepted);
    }

    private static final String KEY_DISABILITY_STATUS = "step5_disability_status";
    private static final String KEY_VETERAN_STATUS = "step5_veteran_status";
    private static final String KEY_CONSENT_VOLUNTARY = "step5_consent_voluntary";
    private static final String KEY_CONSENT_REVIEW = "step5_consent_review";

    private FragmentApplicationConsentBinding binding;
    @Nullable
    private OnConsentStateChangedListener consentListener;
    @Nullable
    private String selectedDisability;
    @Nullable
    private String selectedVeteran;
    private boolean voluntaryConsentAccepted = false;
    private boolean reviewConsentAccepted = false;

    @NonNull
    public static ApplicationConsentFragment newInstance() {
        return new ApplicationConsentFragment();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnConsentStateChangedListener) {
            consentListener = (OnConsentStateChangedListener) context;
        }
    }

    @Nullable
    @Override
    protected NestedScrollView getStepScrollView() {
        return binding != null ? binding.nsvStep5 : null;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentApplicationConsentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState != null) {
            selectedDisability = savedInstanceState.getString(KEY_DISABILITY_STATUS);
            selectedVeteran = savedInstanceState.getString(KEY_VETERAN_STATUS);
            voluntaryConsentAccepted = savedInstanceState.getBoolean(KEY_CONSENT_VOLUNTARY, false);
            reviewConsentAccepted = savedInstanceState.getBoolean(KEY_CONSENT_REVIEW, false);
        }

        setupLabels();
        setupDropdowns();
        setupConsentCheckboxes();
        setupLegalLinksRow();
        renderDropdownDisplays();
        renderConsentStates(false);
        notifyConsentChanged();
    }

    public boolean isAllConsentsAccepted() {
        return voluntaryConsentAccepted && reviewConsentAccepted;
    }

    private void setupLabels() {
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelDisability,
                R.string.app_label_disability_status
        );
        FormFieldHelper.setOptionalLabel(
                binding.tvLabelVeteran,
                R.string.app_label_veteran_status
        );
    }

    private void setupDropdowns() {
        binding.llDropdownDisability.setOnClickListener(v ->
                openDropdown(
                        v,
                        R.string.app_label_disability_status,
                        R.array.app_disability_options,
                        selectedDisability,
                        value -> {
                            selectedDisability = value;
                            renderDropdownDisplays();
                        }
                )
        );
        binding.llDropdownVeteran.setOnClickListener(v ->
                openDropdown(
                        v,
                        R.string.app_label_veteran_status,
                        R.array.app_veteran_options,
                        selectedVeteran,
                        value -> {
                            selectedVeteran = value;
                            renderDropdownDisplays();
                        }
                )
        );
    }

    private void openDropdown(
            @NonNull View triggerView,
            @StringRes int titleRes,
            @ArrayRes int arrayRes,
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

    private void setupConsentCheckboxes() {
        int accentColor = ContextCompat.getColor(requireContext(), R.color.brand_secondary);

        // Consent 1
        ComponentConsentCheckboxBinding consent1 = binding.includeConsentVoluntary;
        String fullText1 = getString(R.string.app_consent_voluntary_full);
        SpannableString spannable1 = new SpannableString(fullText1);
        applyAsteriskSpan(spannable1, fullText1, accentColor);
        consent1.tvConsentText.setText(spannable1);

        View.OnClickListener toggleConsent1 = v -> {
            voluntaryConsentAccepted = !voluntaryConsentAccepted;
            renderConsentStates(UiUtils.areAnimationsEnabled(requireContext()));
            notifyConsentChanged();
        };
        consent1.llConsentBox.setOnClickListener(toggleConsent1);
        FormFieldHelper.attachCheckableAccessibility(
                consent1.llConsentBox,
                () -> voluntaryConsentAccepted
        );

        // Consent 2
        ComponentConsentCheckboxBinding consent2 = binding.includeConsentReview;
        String fullText2 = getString(R.string.app_consent_review_full);
        String termsText = getString(R.string.auth_signup_consent_terms);
        String privacyText = getString(R.string.auth_signup_consent_privacy);
        SpannableString spannable2 = new SpannableString(fullText2);
        FormFieldHelper.applyAccentLinkSpan(
                spannable2,
                fullText2,
                termsText,
                accentColor,
                false,
                () -> openPolicyUrl(R.string.app_url_terms)
        );
        FormFieldHelper.applyAccentLinkSpan(
                spannable2,
                fullText2,
                privacyText,
                accentColor,
                false,
                () -> openPolicyUrl(R.string.app_url_privacy)
        );
        applyAsteriskSpan(spannable2, fullText2, accentColor);
        FormFieldHelper.attachSpanPassthroughTouch(consent2.tvConsentText, spannable2);

        View.OnClickListener toggleConsent2 = v -> {
            reviewConsentAccepted = !reviewConsentAccepted;
            renderConsentStates(UiUtils.areAnimationsEnabled(requireContext()));
            notifyConsentChanged();
        };
        consent2.llConsentBox.setOnClickListener(toggleConsent2);
        FormFieldHelper.attachCheckableAccessibility(
                consent2.llConsentBox,
                () -> reviewConsentAccepted
        );
    }

    private void setupLegalLinksRow() {
        int accentColor = ContextCompat.getColor(requireContext(), R.color.brand_secondary);
        String fullText = getString(R.string.app_legal_links_row);
        String termsText = getString(R.string.auth_signup_consent_terms);
        String privacyText = getString(R.string.auth_signup_consent_privacy);

        SpannableString spannable = new SpannableString(fullText);
        FormFieldHelper.applyAccentLinkSpan(
                spannable,
                fullText,
                termsText,
                accentColor,
                false,
                () -> openPolicyUrl(R.string.app_url_terms)
        );
        FormFieldHelper.applyAccentLinkSpan(
                spannable,
                fullText,
                privacyText,
                accentColor,
                false,
                () -> openPolicyUrl(R.string.app_url_privacy)
        );
        binding.tvLegalLinks.setText(spannable);
        binding.tvLegalLinks.setMovementMethod(LinkMovementMethod.getInstance());
        binding.tvLegalLinks.setHighlightColor(Color.TRANSPARENT);
    }

    private void openPolicyUrl(@StringRes int urlRes) {
        if (binding == null) {
            return;
        }
        FormFieldHelper.openExternalUrl(
                requireContext(),
                binding.getRoot(),
                getString(urlRes)
        );
    }

    private static void applyAsteriskSpan(
            @NonNull SpannableString spannable,
            @NonNull String fullText,
            int accentColor
    ) {
        int asteriskIndex = fullText.lastIndexOf('*');
        if (asteriskIndex >= 0) {
            spannable.setSpan(
                    new ForegroundColorSpan(accentColor),
                    asteriskIndex,
                    asteriskIndex + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }
    }

    private void renderDropdownDisplays() {
        FormFieldHelper.applySelectionDisplay(
                binding.tvDisabilityValue,
                selectedDisability,
                R.string.app_hint_choose_answer
        );
        FormFieldHelper.applySelectionDisplay(
                binding.tvVeteranValue,
                selectedVeteran,
                R.string.app_hint_choose_answer
        );
    }

    private void renderConsentStates(boolean animate) {
        ComponentConsentCheckboxBinding consent1 = binding.includeConsentVoluntary;
        FormFieldHelper.applyCheckboxState(
                consent1.llConsentBox,
                consent1.flCheckboxBox,
                consent1.ivCheckboxCheck,
                voluntaryConsentAccepted,
                animate
        );

        ComponentConsentCheckboxBinding consent2 = binding.includeConsentReview;
        FormFieldHelper.applyCheckboxState(
                consent2.llConsentBox,
                consent2.flCheckboxBox,
                consent2.ivCheckboxCheck,
                reviewConsentAccepted,
                animate
        );
    }

    private void notifyConsentChanged() {
        if (consentListener != null) {
            consentListener.onConsentStateChanged(isAllConsentsAccepted());
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_DISABILITY_STATUS, selectedDisability);
        outState.putString(KEY_VETERAN_STATUS, selectedVeteran);
        outState.putBoolean(KEY_CONSENT_VOLUNTARY, voluntaryConsentAccepted);
        outState.putBoolean(KEY_CONSENT_REVIEW, reviewConsentAccepted);
    }

    @Override
    public void onDetach() {
        consentListener = null;
        super.onDetach();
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
