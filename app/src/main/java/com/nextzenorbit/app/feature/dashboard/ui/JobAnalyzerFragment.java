package com.nextzenorbit.app.feature.dashboard.ui;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentJobAnalyzerBinding;
import com.nextzenorbit.app.feature.application.ui.BottomSheetSelectionDialog;

import java.util.Arrays;
import java.util.List;

/**
 * Job Description Analyzer screen offering resume selection, multiline job description input,
 * dynamic character counter with guidance, and a stationary outer container box.
 */
public class JobAnalyzerFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;

    private static final List<String> DEMO_RESUME_OPTIONS = Arrays.asList(
            "Michael Benedict Rentapalli's Resume",
            "Anirudh Parupalli's Resume",
            "Untitled Resume"
    );

    @Nullable
    private FragmentJobAnalyzerBinding binding;
    @Nullable
    private String selectedResume;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentJobAnalyzerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupResumeSelector();
        setupJobDescriptionWatcher();
        setupAnalyzeButton();
        updateCharCounter(0);
    }

    /**
     * Smoothly scrolls the job analyzer content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvJobAnalyzerContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llJobAnalyzerIntro;
        final View contentView = binding.llJobAnalyzerScrollContent;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        binding.llJobAnalyzerFormCard.setClipToOutline(true);

        ViewCompat.setOnApplyWindowInsetsListener(binding.llJobAnalyzerRoot, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            introView.setPaddingRelative(
                    baseStart + sysInsets.left,
                    UiUtils.dpToPxInt(requireContext(), 8),
                    baseEnd + sysInsets.right,
                    UiUtils.dpToPxInt(requireContext(), 8)
            );
            contentView.setPaddingRelative(
                    contentView.getPaddingStart(),
                    contentView.getPaddingTop(),
                    contentView.getPaddingEnd(),
                    sysInsets.bottom + UiUtils.dpToPxInt(requireContext(), 16)
            );
            return windowInsets;
        });

        binding.llJobAnalyzerRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llJobAnalyzerRoot);
            }
        });
    }

    private void setupResumeSelector() {
        if (binding == null) {
            return;
        }
        UiUtils.attachPressScaleFeedback(binding.flSelectResume, PRESS_SCALE);
        binding.flSelectResume.setOnClickListener(v -> {
            Context context = getContext();
            if (context == null || binding == null) {
                return;
            }
            BottomSheetSelectionDialog.show(
                    context,
                    getString(R.string.job_analyzer_label_compare_resume),
                    DEMO_RESUME_OPTIONS,
                    selectedResume,
                    (index, value) -> {
                        if (binding == null) {
                            return;
                        }
                        selectedResume = value;
                        binding.tvSelectedResume.setText(value);
                        binding.tvSelectedResume.setTextColor(
                                ContextCompat.getColor(context, R.color.home_text_primary)
                        );
                    },
                    null
            );
        });
    }

    private void setupJobDescriptionWatcher() {
        if (binding == null) {
            return;
        }
        binding.etJobDescription.addTextChangedListener(new TextWatcher() {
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
                int length = s != null ? s.length() : 0;
                updateCharCounter(length);
            }
        });
    }

    private void updateCharCounter(int count) {
        if (binding == null) {
            return;
        }
        binding.tvCharCounter.setText(getString(R.string.job_analyzer_char_counter_fmt, count));
    }

    private void setupAnalyzeButton() {
        if (binding == null) {
            return;
        }
        UiUtils.attachPressScaleFeedback(binding.btnAnalyzeMatch, PRESS_SCALE);
        binding.btnAnalyzeMatch.setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).openJobAnalysisResultsScreen();
            }
        });
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
