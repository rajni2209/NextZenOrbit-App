package com.nextzenorbit.app.feature.dashboard.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentJobAnalysisResultsBinding;
import com.nextzenorbit.app.feature.dashboard.model.JobAnalysisDemoData;

import java.util.List;

/**
 * Job Analysis Results screen displaying the overall match score, 4-axis radar score breakdown,
 * actionable recommendations bullet list, matched/missing skill chips, single-selectable resume
 * optimization modes, daily usage indicator, and action buttons.
 */
public class JobAnalysisResultsFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;

    @Nullable
    private FragmentJobAnalysisResultsBinding binding;
    private int selectedOptimizationOption = JobAnalysisDemoData.DEFAULT_SELECTED_OPTIMIZATION_OPTION;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentJobAnalysisResultsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupMatchScore();
        setupScoreBreakdown();
        setupRecommendations();
        setupSkills();
        setupOptimizationOptions();
        setupActionButtons();
    }

    /**
     * Smoothly scrolls the job analysis results content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvJobAnalysisResultsContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llJobAnalysisResultsIntro;
        final View contentView = binding.llJobAnalysisResultsScrollContent;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llJobAnalysisResultsRoot, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            introView.setPaddingRelative(
                    baseStart + sysInsets.left,
                    UiUtils.dpToPxInt(requireContext(), 12),
                    baseEnd + sysInsets.right,
                    UiUtils.dpToPxInt(requireContext(), 8)
            );
            contentView.setPaddingRelative(
                    contentView.getPaddingStart(),
                    contentView.getPaddingTop(),
                    contentView.getPaddingEnd(),
                    sysInsets.bottom + UiUtils.dpToPxInt(requireContext(), 24)
            );
            return windowInsets;
        });

        binding.llJobAnalysisResultsRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llJobAnalysisResultsRoot);
            }
        });
    }

    private void setupMatchScore() {
        if (binding == null) {
            return;
        }
        binding.includeCardMatchScore.circularScoreView.setScore(JobAnalysisDemoData.OVERALL_MATCH_SCORE);
        binding.includeCardMatchScore.tvMatchScoreDesc.setText(JobAnalysisDemoData.MATCH_SCORE_DESCRIPTION);
        binding.includeCardMatchScore.pbHorizontalMatchScore.setProgress(JobAnalysisDemoData.OVERALL_MATCH_SCORE);
    }

    private void setupScoreBreakdown() {
        if (binding == null) {
            return;
        }
        binding.includeCardScoreBreakdown.radarChartView.setScores(
                JobAnalysisDemoData.TECHNICAL_SCORE,
                JobAnalysisDemoData.EXPERIENCE_SCORE,
                JobAnalysisDemoData.EDUCATION_SCORE,
                JobAnalysisDemoData.SOFT_SKILLS_SCORE
        );
    }

    private void setupRecommendations() {
        if (binding == null) {
            return;
        }
        binding.includeCardRecommendations.tvRecommendationsSubtitle.setText(
                JobAnalysisDemoData.RECOMMENDATIONS_SUBTITLE
        );

        LinearLayout listContainer = binding.includeCardRecommendations.llRecommendationsList;
        listContainer.removeAllViews();
        List<String> items = JobAnalysisDemoData.RECOMMENDATIONS;
        Context context = requireContext();

        for (int i = 0; i < items.size(); i++) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.TOP);

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rowParams.topMargin = UiUtils.dpToPxInt(context, i == 0 ? 4 : 8);
            row.setLayoutParams(rowParams);

            View dot = new View(context);
            int dotSize = UiUtils.dpToPxInt(context, 6);
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dotSize, dotSize);
            dotParams.topMargin = UiUtils.dpToPxInt(context, 6);
            dotParams.rightMargin = UiUtils.dpToPxInt(context, 10);
            dot.setLayoutParams(dotParams);
            dot.setBackgroundResource(R.drawable.bg_dashboard_notification_dot);

            TextView tvText = new TextView(context);
            tvText.setLayoutParams(new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
            ));
            tvText.setText(items.get(i));
            tvText.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.home_text_secondary));
            tvText.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tvText.setLineSpacing(0f, 1.15f);

            row.addView(dot);
            row.addView(tvText);
            listContainer.addView(row);
        }
    }

    private void setupSkills() {
        if (binding == null) {
            return;
        }
        List<String> matched = JobAnalysisDemoData.MATCHED_SKILLS;
        List<String> missing = JobAnalysisDemoData.MISSING_SKILLS;

        binding.includeCardSkills.tvMatchedSkillsTitle.setText("Matched Skills (" + matched.size() + ")");
        binding.includeCardSkills.tvMatchedSkillsList.setText(joinSkills(matched));

        binding.includeCardSkills.tvMissingSkillsTitle.setText("Missing Skills (" + missing.size() + ")");
        binding.includeCardSkills.tvMissingSkillsList.setText(joinSkills(missing));
    }

    @NonNull
    private static String joinSkills(@NonNull List<String> skills) {
        if (skills.isEmpty()) {
            return "None";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < skills.size(); i++) {
            if (i > 0) {
                if (i == skills.size() - 1) {
                    sb.append(", and ");
                } else {
                    sb.append(", ");
                }
            }
            sb.append(skills.get(i));
        }
        sb.append(".");
        return sb.toString();
    }

    private void setupOptimizationOptions() {
        if (binding == null) {
            return;
        }
        View opt1 = binding.includeCardResumeOptimization.optKeepFactual;
        View opt2 = binding.includeCardResumeOptimization.optEnhanceStrategically;
        View opt3 = binding.includeCardResumeOptimization.optModernizeMatch;

        UiUtils.attachPressScaleFeedback(opt1, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(opt2, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(opt3, PRESS_SCALE);

        opt1.setOnClickListener(v -> selectOptimizationOption(0));
        opt2.setOnClickListener(v -> selectOptimizationOption(1));
        opt3.setOnClickListener(v -> selectOptimizationOption(2));

        updateOptimizationSelectionUi();
    }

    private void selectOptimizationOption(int index) {
        this.selectedOptimizationOption = index;
        updateOptimizationSelectionUi();
    }

    private void updateOptimizationSelectionUi() {
        if (binding == null) {
            return;
        }
        View opt1 = binding.includeCardResumeOptimization.optKeepFactual;
        View opt2 = binding.includeCardResumeOptimization.optEnhanceStrategically;
        View opt3 = binding.includeCardResumeOptimization.optModernizeMatch;

        opt1.setSelected(selectedOptimizationOption == 0);
        opt2.setSelected(selectedOptimizationOption == 1);
        opt3.setSelected(selectedOptimizationOption == 2);
    }

    private void setupActionButtons() {
        if (binding == null) {
            return;
        }
        View btnOptimize = binding.includeCardResumeOptimization.btnOptimizeResume;
        View btnEdit = binding.includeCardResumeOptimization.btnEditManually;

        UiUtils.attachPressScaleFeedback(btnOptimize, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(btnEdit, PRESS_SCALE);

        btnOptimize.setOnClickListener(v -> {
            // Future resume optimization action
        });
        btnEdit.setOnClickListener(v -> {
            // Future manual edit action
        });
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
