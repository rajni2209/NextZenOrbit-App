package com.nextzenorbit.app.feature.dashboard.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentDashboardQuickActionBinding;
import com.nextzenorbit.app.databinding.ComponentDashboardStatCardBinding;
import com.nextzenorbit.app.databinding.FragmentDashboardBinding;

/**
 * Main candidate dashboard content displaying the static welcome header, five overview
 * statistics cards, three Quick Actions cards, and the Your Team's Work empty state.
 */
public class DashboardFragment extends Fragment {

    /**
     * Callback host for placeholder dashboard actions.
     */
    public interface OnDashboardActionListener {
        void onDashboardPlaceholderAction(@NonNull String featureTitle);

        void onUploadResumePlaceholderClicked();

        void onViewResumeClicked();

        void onAnalyseJobClicked();

        void onTrackApplicationClicked();
    }

    private static final long ENTRANCE_DURATION_MS = 270L;
    private static final float PRESS_SCALE = 0.98f;
    private static final int COMPACT_QUICK_ACTION_WIDTH_DP = 360;
    private static final float LARGE_FONT_SCALE_THRESHOLD = 1.15f;

    @Nullable
    private FragmentDashboardBinding binding;
    @Nullable
    private OnDashboardActionListener actionListener;
    @Nullable
    private AnimatorSet entranceAnimator;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnDashboardActionListener) {
            actionListener = (OnDashboardActionListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupWelcomeGreeting();
        setupStatisticsCards();
        setupQuickActions();
        setupTeamEmptyState();
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View contentView = binding.llDashboardContent;
        final int baseStart = contentView.getPaddingStart();
        final int baseEnd = contentView.getPaddingEnd();
        final int baseBottom = contentView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.nsvDashboardContent, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            int topPadding = Math.round(8 * getResources().getDisplayMetrics().density);
            contentView.setPaddingRelative(
                    baseStart + sysInsets.left,
                    topPadding,
                    baseEnd + sysInsets.right,
                    baseBottom
            );
            return windowInsets;
        });

        binding.nsvDashboardContent.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.nsvDashboardContent);
            }
        });
    }

    /**
     * Smoothly scrolls the dashboard content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvDashboardContent.smoothScrollTo(0, 0);
        }
    }

    private void setupWelcomeGreeting() {
        if (binding == null) {
            return;
        }
        String fullGreeting = getString(R.string.dashboard_greeting_full);
        String highlight = getString(R.string.dashboard_greeting_highlight);
        SpannableString spannable = new SpannableString(fullGreeting);
        int start = fullGreeting.indexOf(highlight);
        if (start >= 0) {
            int accentColor = ContextCompat.getColor(requireContext(), R.color.brand_secondary);
            spannable.setSpan(
                    new ForegroundColorSpan(accentColor),
                    start,
                    start + highlight.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }
        binding.tvDashboardGreeting.setText(spannable);
    }

    private void setupStatisticsCards() {
        if (binding == null) {
            return;
        }
        bindStatCard(
                binding.includeStatTotalActivities,
                R.drawable.ic_layers_outline,
                R.string.dashboard_stat_total_activities_value,
                R.string.dashboard_stat_total_activities_label
        );
        bindStatCard(
                binding.includeStatResumes,
                R.drawable.ic_nav_resumes,
                R.string.dashboard_stat_resumes_value,
                R.string.dashboard_stat_resumes_label
        );
        bindStatCard(
                binding.includeStatApplications,
                R.drawable.ic_nav_applications,
                R.string.dashboard_stat_applications_value,
                R.string.dashboard_stat_applications_label
        );
        bindStatCard(
                binding.includeStatAvgMatch,
                R.drawable.ic_nav_job_analyzer,
                R.string.dashboard_stat_avg_match_value,
                R.string.dashboard_stat_avg_match_label
        );
        bindStatCard(
                binding.includeStatAiCredits,
                R.drawable.ic_infinity,
                R.string.dashboard_stat_ai_credits_value,
                R.string.dashboard_stat_ai_credits_label
        );
    }

    private void bindStatCard(
            @NonNull ComponentDashboardStatCardBinding cardBinding,
            @DrawableRes int iconRes,
            @StringRes int valueRes,
            @StringRes int labelRes
    ) {
        cardBinding.ivStatIcon.setImageResource(iconRes);
        cardBinding.tvStatValue.setText(valueRes);
        cardBinding.tvStatLabel.setText(labelRes);

        String label = getString(labelRes);
        UiUtils.attachPressScaleFeedback(cardBinding.statCardContainer, PRESS_SCALE);
        cardBinding.statCardContainer.setOnClickListener(v -> notifyPlaceholderAction(label));
    }

    private void setupQuickActions() {
        if (binding == null) {
            return;
        }
        bindQuickActionCard(
                binding.includeQaCreateResume,
                R.drawable.bg_dashboard_qa_resume,
                R.drawable.bg_dashboard_qa_resume_icon,
                R.drawable.ic_nav_resumes,
                R.color.brand_secondary,
                R.string.dashboard_qa_create_resume_title,
                R.string.dashboard_qa_create_resume_desc,
                R.string.dashboard_qa_create_resume_cta,
                false,
                v -> {
                    if (actionListener != null) {
                        actionListener.onViewResumeClicked();
                    }
                }
        );

        bindQuickActionCard(
                binding.includeQaAnalyzeJob,
                R.drawable.bg_dashboard_qa_analyzer,
                R.drawable.bg_dashboard_qa_analyzer_icon,
                R.drawable.ic_nav_job_analyzer,
                R.color.brand_purple,
                R.string.dashboard_qa_analyze_job_title,
                R.string.dashboard_qa_analyze_job_desc,
                R.string.dashboard_qa_analyze_job_cta,
                true,
                v -> {
                    if (actionListener != null) {
                        actionListener.onAnalyseJobClicked();
                    }
                }
        );

        bindQuickActionCard(
                binding.includeQaTrackApplication,
                R.drawable.bg_dashboard_qa_tracker,
                R.drawable.bg_dashboard_qa_tracker_icon,
                R.drawable.ic_nav_applications,
                R.color.dashboard_qa_tracker_accent,
                R.string.dashboard_qa_track_app_title,
                R.string.dashboard_qa_track_app_desc,
                R.string.dashboard_qa_track_app_cta,
                false,
                v -> {
                    if (actionListener != null) {
                        actionListener.onTrackApplicationClicked();
                    }
                }
        );
    }

    private void bindQuickActionCard(
            @NonNull ComponentDashboardQuickActionBinding cardBinding,
            @DrawableRes int cardBackgroundRes,
            @DrawableRes int iconContainerBgRes,
            @DrawableRes int iconRes,
            @ColorRes int iconTintRes,
            @StringRes int titleRes,
            @StringRes int descriptionRes,
            @StringRes int ctaRes,
            boolean showAiBadge,
            @NonNull View.OnClickListener clickListener
    ) {
        Context context = requireContext();
        cardBinding.qaCardContainer.setBackgroundResource(cardBackgroundRes);
        cardBinding.flQaIconContainer.setBackgroundResource(iconContainerBgRes);
        cardBinding.ivQaIcon.setImageResource(iconRes);
        ImageViewCompat.setImageTintList(
                cardBinding.ivQaIcon,
                ContextCompat.getColorStateList(context, iconTintRes)
        );

        cardBinding.tvQaTitle.setText(titleRes);
        cardBinding.tvQaDescription.setText(descriptionRes);
        cardBinding.tvQaBadge.setVisibility(showAiBadge ? View.VISIBLE : View.GONE);
        cardBinding.btnQaAction.setText(ctaRes);
        applyResponsiveQuickActionLayout(cardBinding);

        UiUtils.attachPressScaleFeedback(cardBinding.qaCardContainer, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(cardBinding.btnQaAction, PRESS_SCALE);
        cardBinding.qaCardContainer.setOnClickListener(clickListener);
        cardBinding.btnQaAction.setOnClickListener(clickListener);
    }

    private void applyResponsiveQuickActionLayout(
            @NonNull ComponentDashboardQuickActionBinding cardBinding
    ) {
        int screenWidthDp = getResources().getConfiguration().screenWidthDp;
        float fontScale = getResources().getConfiguration().fontScale;
        boolean useStackedLayout = screenWidthDp < COMPACT_QUICK_ACTION_WIDTH_DP
                || fontScale >= LARGE_FONT_SCALE_THRESHOLD;
        if (!useStackedLayout) {
            return;
        }

        ConstraintLayout container = cardBinding.qaCardContainer;
        ConstraintSet set = new ConstraintSet();
        set.clone(container);

        set.clear(R.id.fl_qa_icon_container, ConstraintSet.BOTTOM);

        set.clear(R.id.ll_qa_text, ConstraintSet.BOTTOM);
        set.clear(R.id.ll_qa_text, ConstraintSet.END);
        set.connect(R.id.ll_qa_text, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 0);
        set.setMargin(R.id.ll_qa_text, ConstraintSet.END, 0);

        int topGapPx = getResources().getDimensionPixelSize(R.dimen.dashboard_card_spacing);
        set.clear(R.id.btn_qa_action, ConstraintSet.TOP);
        set.clear(R.id.btn_qa_action, ConstraintSet.END);
        set.connect(R.id.btn_qa_action, ConstraintSet.TOP, R.id.ll_qa_text, ConstraintSet.BOTTOM, topGapPx);
        set.connect(R.id.btn_qa_action, ConstraintSet.START, R.id.ll_qa_text, ConstraintSet.START, 0);
        set.connect(R.id.btn_qa_action, ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM, 0);

        set.applyTo(container);
    }

    private void setupTeamEmptyState() {
        if (binding == null) {
            return;
        }
        UiUtils.attachPressScaleFeedback(
                binding.includeTeamEmptyState.btnTeamUploadResume,
                PRESS_SCALE
        );
        binding.includeTeamEmptyState.btnTeamUploadResume.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onUploadResumePlaceholderClicked();
            }
        });
    }

    private void notifyPlaceholderAction(@NonNull String featureTitle) {
        if (actionListener != null) {
            actionListener.onDashboardPlaceholderAction(featureTitle);
        }
    }

    @Override
    public void onDetach() {
        actionListener = null;
        super.onDetach();
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
