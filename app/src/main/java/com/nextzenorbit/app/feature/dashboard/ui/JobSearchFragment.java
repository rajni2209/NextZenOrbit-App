package com.nextzenorbit.app.feature.dashboard.ui;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentJobSearchBinding;
import com.nextzenorbit.app.feature.application.ui.BottomSheetSelectionDialog;
import com.nextzenorbit.app.feature.dashboard.model.JobSearchDemoData;

import java.util.List;

/**
 * Job Search screen providing primary search inputs, country and sort dropdowns,
 * expandable advanced filters (salary, exclude keywords, posted within, employment type),
 * and fixed action buttons for searching jobs and viewing the auto-apply queue.
 */
public class JobSearchFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;

    @Nullable
    private FragmentJobSearchBinding binding;

    @Nullable
    private String selectedCountry = JobSearchDemoData.DEFAULT_COUNTRY;
    @Nullable
    private String selectedSort = JobSearchDemoData.DEFAULT_SORT;
    private boolean isFiltersExpanded = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentJobSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupDropdowns();
        setupMoreFiltersAccordion();
        setupChips();
        setupActionButtons();
    }

    /**
     * Smoothly scrolls the job search content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvJobSearchContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llJobSearchIntro;
        final View actionsRoot = binding.includeJobSearchActions.llJobSearchActionsRoot;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llJobSearchRoot, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime()
            );
            introView.setPaddingRelative(
                    baseStart + sysInsets.left,
                    UiUtils.dpToPxInt(requireContext(), 12),
                    baseEnd + sysInsets.right,
                    UiUtils.dpToPxInt(requireContext(), 8)
            );
            actionsRoot.setPaddingRelative(
                    actionsRoot.getPaddingStart(),
                    actionsRoot.getPaddingTop(),
                    actionsRoot.getPaddingEnd(),
                    sysInsets.bottom + UiUtils.dpToPxInt(requireContext(), 12)
            );
            return windowInsets;
        });

        binding.llJobSearchRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llJobSearchRoot);
            }
        });
    }

    private void setupDropdowns() {
        if (binding == null) {
            return;
        }

        // Country Dropdown
        View flCountry = binding.includeJobSearchFields.flSelectCountry;
        UiUtils.attachPressScaleFeedback(flCountry, PRESS_SCALE);
        flCountry.setOnClickListener(v -> {
            Context context = getContext();
            if (context == null || binding == null) {
                return;
            }
            BottomSheetSelectionDialog.show(
                    context,
                    getString(R.string.job_search_label_country),
                    JobSearchDemoData.COUNTRIES,
                    selectedCountry,
                    (index, value) -> {
                        if (binding == null) {
                            return;
                        }
                        selectedCountry = value;
                        binding.includeJobSearchFields.tvSelectedCountry.setText(value);
                    },
                    null
            );
        });

        // Sort By Dropdown
        View flSort = binding.includeJobSearchFields.flSelectSortBy;
        UiUtils.attachPressScaleFeedback(flSort, PRESS_SCALE);
        flSort.setOnClickListener(v -> {
            Context context = getContext();
            if (context == null || binding == null) {
                return;
            }
            BottomSheetSelectionDialog.show(
                    context,
                    getString(R.string.job_search_label_sort_by),
                    JobSearchDemoData.SORT_OPTIONS,
                    selectedSort,
                    (index, value) -> {
                        if (binding == null) {
                            return;
                        }
                        selectedSort = value;
                        binding.includeJobSearchFields.tvSelectedSortBy.setText(value);
                    },
                    null
            );
        });
    }

    private void setupMoreFiltersAccordion() {
        if (binding == null) {
            return;
        }

        View header = binding.includeJobSearchFilters.rlMoreFiltersHeader;
        UiUtils.attachPressScaleFeedback(header, PRESS_SCALE);
        header.setOnClickListener(v -> {
            if (binding == null) {
                return;
            }
            isFiltersExpanded = !isFiltersExpanded;
            View content = binding.includeJobSearchFilters.llMoreFiltersContent;
            ImageView chevron = binding.includeJobSearchFilters.ivMoreFiltersChevron;

            content.setVisibility(isFiltersExpanded ? View.VISIBLE : View.GONE);
            float targetRotation = isFiltersExpanded ? 180f : 0f;

            if (UiUtils.areAnimationsEnabled(requireContext())) {
                ObjectAnimator.ofFloat(chevron, View.ROTATION, chevron.getRotation(), targetRotation)
                        .setDuration(200L)
                        .start();
            } else {
                chevron.setRotation(targetRotation);
            }
        });
    }

    private void setupChips() {
        if (binding == null) {
            return;
        }

        // Posted within chips
        ChipGroup cgPosted = binding.includeJobSearchFilters.cgPostedWithin;
        populateChipGroup(cgPosted, JobSearchDemoData.POSTED_WITHIN_OPTIONS, JobSearchDemoData.DEFAULT_POSTED_WITHIN);

        // Employment type chips
        ChipGroup cgType = binding.includeJobSearchFilters.cgEmploymentType;
        populateChipGroup(cgType, JobSearchDemoData.EMPLOYMENT_TYPE_OPTIONS, JobSearchDemoData.DEFAULT_EMPLOYMENT_TYPE);
    }

    private void populateChipGroup(@NonNull ChipGroup group, @NonNull List<String> options, @NonNull String defaultSelected) {
        group.removeAllViews();
        Context context = requireContext();
        int activeColor = ContextCompat.getColor(context, R.color.brand_secondary);
        int inactiveBg = ContextCompat.getColor(context, R.color.app_input_bg);
        int textPrimary = ContextCompat.getColor(context, R.color.home_text_primary);
        int textWhite = ContextCompat.getColor(context, R.color.white);

        for (int i = 0; i < options.size(); i++) {
            String option = options.get(i);
            Chip chip = new Chip(context);
            chip.setText(option);
            chip.setCheckable(true);
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f);

            boolean isDefault = option.equals(defaultSelected);
            chip.setChecked(isDefault);

            updateChipColors(chip, isDefault, activeColor, inactiveBg, textWhite, textPrimary);

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    updateChipColors(chip, true, activeColor, inactiveBg, textWhite, textPrimary);
                } else {
                    updateChipColors(chip, false, activeColor, inactiveBg, textWhite, textPrimary);
                }
            });

            group.addView(chip);
        }
    }

    private static void updateChipColors(
            @NonNull Chip chip,
            boolean isChecked,
            int activeColor,
            int inactiveBg,
            int textWhite,
            int textPrimary
    ) {
        chip.setChipBackgroundColor(ColorStateList.valueOf(isChecked ? activeColor : inactiveBg));
        chip.setTextColor(isChecked ? textWhite : textPrimary);
        chip.setChipStrokeWidth(isChecked ? 0f : 1f);
        chip.setChipStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(chip.getContext(), R.color.home_border_subtle)));
    }

    private void setupActionButtons() {
        if (binding == null) {
            return;
        }

        View btnSearch = binding.includeJobSearchActions.btnSearchJobs;
        View btnQueue = binding.includeJobSearchActions.btnQueue;

        UiUtils.attachPressScaleFeedback(btnSearch, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(btnQueue, PRESS_SCALE);

        btnSearch.setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).openJobSearchResultsScreen();
            }
        });

        btnQueue.setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).openAutoApplyQueueScreen();
            }
        });
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
