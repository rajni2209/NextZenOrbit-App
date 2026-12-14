package com.nextzenorbit.app.feature.application.ui;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentOnlinePresenceBinding;

import java.util.Arrays;
import java.util.List;

/**
 * Step 3 of 3: Online presence &amp; documents UI screen.
 */
public class OnlinePresenceFragment extends BaseApplicationStepFragment {

    private static final String KEY_HEAR_ABOUT_US = "step3_hear_about_us";
    private static final float PRESS_SCALE = 0.98f;

    private FragmentOnlinePresenceBinding binding;
    @Nullable
    private String selectedHearAboutUs;

    @NonNull
    public static OnlinePresenceFragment newInstance() {
        return new OnlinePresenceFragment();
    }

    @Nullable
    @Override
    protected NestedScrollView getStepScrollView() {
        return binding != null ? binding.nsvStep3 : null;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentOnlinePresenceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState != null) {
            selectedHearAboutUs = savedInstanceState.getString(KEY_HEAR_ABOUT_US);
        }

        setupLabels();
        setupBrowseFilesVisual();
        setupHearAboutUsDropdown();
        setupInputBehaviors();
        renderHearAboutUsDisplay();
    }

    private void setupLabels() {
        FormFieldHelper.setOptionalLabel(binding.tvLabelLinkedin, R.string.app_label_linkedin);
        FormFieldHelper.setOptionalLabel(binding.tvLabelGithub, R.string.app_label_github);
        FormFieldHelper.setOptionalLabel(binding.tvLabelPortfolio, R.string.app_label_portfolio);
        FormFieldHelper.setOptionalLabel(binding.tvLabelCoverLetter, R.string.app_label_cover_letter);
        FormFieldHelper.setOptionalLabel(binding.tvLabelHearAboutUs, R.string.app_label_hear_about_us);
    }

    private void setupBrowseFilesVisual() {
        UiUtils.attachPressScaleFeedback(binding.btnBrowseFiles, PRESS_SCALE);
        // Visual placeholder only: no file picker or upload implementation at this phase.
        binding.btnBrowseFiles.setOnClickListener(v -> FormFieldHelper.hideKeyboard(v));
    }

    private void setupHearAboutUsDropdown() {
        List<String> options = Arrays.asList(
                getResources().getStringArray(R.array.app_hear_about_us)
        );
        binding.llDropdownHearAboutUs.setOnClickListener(v -> {
            FormFieldHelper.hideKeyboard(v);
            v.setActivated(true);
            BottomSheetSelectionDialog.show(
                    requireContext(),
                    getString(R.string.app_label_hear_about_us),
                    options,
                    selectedHearAboutUs,
                    (index, value) -> {
                        selectedHearAboutUs = value;
                        renderHearAboutUsDisplay();
                    },
                    () -> {
                        if (binding != null) {
                            binding.llDropdownHearAboutUs.setActivated(false);
                        }
                    }
            );
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupInputBehaviors() {
        FormFieldHelper.attachFocusScrollAssistance(
                binding.nsvStep3,
                binding.etLinkedinUrl,
                binding.etGithubUrl,
                binding.etPortfolioUrl,
                binding.etCoverLetter
        );

        binding.etCoverLetter.setOnTouchListener((v, event) -> {
            if (binding != null && binding.etCoverLetter.canScrollVertically(-1)
                    || (binding != null && binding.etCoverLetter.canScrollVertically(1))) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
                if ((event.getActionMasked() & MotionEvent.ACTION_MASK) == MotionEvent.ACTION_UP) {
                    v.getParent().requestDisallowInterceptTouchEvent(false);
                }
            }
            return false;
        });
    }

    private void renderHearAboutUsDisplay() {
        FormFieldHelper.applySelectionDisplay(
                binding.tvHearAboutUsValue,
                selectedHearAboutUs,
                R.string.app_hint_choose_answer
        );
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_HEAR_ABOUT_US, selectedHearAboutUs);
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
