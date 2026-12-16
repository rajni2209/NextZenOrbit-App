package com.nextzenorbit.app.feature.dashboard.ui;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentApplicationsBinding;
import com.nextzenorbit.app.feature.application.ui.BottomSheetSelectionDialog;
import com.nextzenorbit.app.feature.dashboard.model.ApplicationModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Application Tracker Fragment providing dynamic statistics, local search & status filtering,
 * status tabs, vertical application rows, and an Add Application bottom sheet trigger.
 */
public class ApplicationsFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;
    private static final List<String> STATUS_FILTER_OPTIONS = Arrays.asList(
            "All statuses", "Applied", "Screening", "Interview", "Offer"
    );

    @Nullable
    private FragmentApplicationsBinding binding;
    @Nullable
    private ApplicationsAdapter adapter;

    private final List<ApplicationModel> masterApplicationsList = new ArrayList<>();
    private int selectedStatusTab = 0; // 0: Applied, 1: Screening, 2: Interview, 3: Offer
    private int selectedStatusFilterIndex = 0; // 0: All statuses
    @NonNull
    private String filterQuery = "";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentApplicationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        initDefaultTestData();
        setupRecyclerView();
        setupStatusTabs();
        setupSearchAndFilter();
        setupAddButton();
        refreshAllData();
    }

    /**
     * Smoothly scrolls the applications content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvApplicationsContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llApplicationsIntro;
        final View contentView = binding.llApplicationsScrollContent;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llApplicationsRoot, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime()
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

        binding.llApplicationsRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llApplicationsRoot);
            }
        });
    }

    private void initDefaultTestData() {
        if (masterApplicationsList.isEmpty()) {
            masterApplicationsList.add(new ApplicationModel(
                    "test-google-1",
                    "Google",
                    "Backend Developer",
                    "Applied",
                    "13 Dec",
                    "https://careers.google.com",
                    "23 Dec",
                    "Initial test application"
            ));
        }
    }

    private void setupRecyclerView() {
        if (binding == null) {
            return;
        }
        RecyclerView rv = binding.rvApplicationsList;
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ApplicationsAdapter();
        adapter.setOnApplicationMenuActionListener(new ApplicationsAdapter.OnApplicationMenuActionListener() {
            @Override
            public void onEditApplication(@NonNull ApplicationModel application) {
                AddApplicationBottomSheet sheet = new AddApplicationBottomSheet();
                sheet.setApplicationToEdit(application);
                sheet.setOnApplicationAddedListener(app -> refreshAllData());
                sheet.show(getChildFragmentManager(), "edit_application_bottom_sheet");
            }

            @Override
            public void onDeleteApplication(@NonNull ApplicationModel application) {
                SettingsConfirmationDialog dialog = SettingsConfirmationDialog.newInstanceForDeleteApplication(() -> {
                    masterApplicationsList.remove(application);
                    refreshAllData();
                });
                dialog.show(getChildFragmentManager(), "delete_application_confirmation_dialog");
            }
        });
        rv.setAdapter(adapter);
    }

    private void setupStatusTabs() {
        if (binding == null) {
            return;
        }
        View tabApplied = binding.tabApplied;
        View tabScreening = binding.tabScreening;
        View tabInterview = binding.tabInterview;
        View tabOffer = binding.tabOffer;

        UiUtils.attachPressScaleFeedback(tabApplied, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(tabScreening, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(tabInterview, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(tabOffer, PRESS_SCALE);

        tabApplied.setOnClickListener(v -> selectStatusTab(0));
        tabScreening.setOnClickListener(v -> selectStatusTab(1));
        tabInterview.setOnClickListener(v -> selectStatusTab(2));
        tabOffer.setOnClickListener(v -> selectStatusTab(3));
    }

    private void selectStatusTab(int tabIndex) {
        this.selectedStatusTab = tabIndex;
        updateStatusTabsUi();
        applyFiltersAndRefreshList();
    }

    private void updateStatusTabsUi() {
        if (binding == null) {
            return;
        }
        int activeColor = ContextCompat.getColor(requireContext(), R.color.brand_secondary);
        int inactiveColor = ContextCompat.getColor(requireContext(), R.color.home_text_secondary);
        int transparent = ContextCompat.getColor(requireContext(), android.R.color.transparent);

        binding.tvTabApplied.setTextColor(selectedStatusTab == 0 ? activeColor : inactiveColor);
        binding.tvTabApplied.setTypeface(null, selectedStatusTab == 0 ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        binding.indicatorTabApplied.setBackgroundColor(selectedStatusTab == 0 ? activeColor : transparent);

        binding.tvTabScreening.setTextColor(selectedStatusTab == 1 ? activeColor : inactiveColor);
        binding.tvTabScreening.setTypeface(null, selectedStatusTab == 1 ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        binding.indicatorTabScreening.setBackgroundColor(selectedStatusTab == 1 ? activeColor : transparent);

        binding.tvTabInterview.setTextColor(selectedStatusTab == 2 ? activeColor : inactiveColor);
        binding.tvTabInterview.setTypeface(null, selectedStatusTab == 2 ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        binding.indicatorTabInterview.setBackgroundColor(selectedStatusTab == 2 ? activeColor : transparent);

        binding.tvTabOffer.setTextColor(selectedStatusTab == 3 ? activeColor : inactiveColor);
        binding.tvTabOffer.setTypeface(null, selectedStatusTab == 3 ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        binding.indicatorTabOffer.setBackgroundColor(selectedStatusTab == 3 ? activeColor : transparent);
    }

    private void setupSearchAndFilter() {
        if (binding == null) {
            return;
        }
        binding.includeApplicationFilters.etAppSearch.addTextChangedListener(new TextWatcher() {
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
                filterQuery = s != null ? s.toString().trim().toLowerCase(Locale.US) : "";
                applyFiltersAndRefreshList();
            }
        });

        View flFilter = binding.includeApplicationFilters.flStatusFilter;
        UiUtils.attachPressScaleFeedback(flFilter, PRESS_SCALE);
        flFilter.setOnClickListener(v -> {
            Context context = getContext();
            if (context == null || binding == null) {
                return;
            }
            BottomSheetSelectionDialog.show(
                    context,
                    getString(R.string.app_sheet_label_status),
                    STATUS_FILTER_OPTIONS,
                    STATUS_FILTER_OPTIONS.get(selectedStatusFilterIndex),
                    (index, value) -> {
                        if (binding == null) {
                            return;
                        }
                        selectedStatusFilterIndex = index;
                        binding.includeApplicationFilters.tvSelectedStatusFilter.setText(value);

                        if (index > 0 && index <= 4) {
                            selectedStatusTab = index - 1;
                            updateStatusTabsUi();
                        }
                        applyFiltersAndRefreshList();
                    },
                    null
            );
        });
    }

    private void setupAddButton() {
        if (binding == null) {
            return;
        }
        View btnAdd = binding.btnAddApplication;
        UiUtils.attachPressScaleFeedback(btnAdd, PRESS_SCALE);
        btnAdd.setOnClickListener(v -> openAddApplicationBottomSheet());
    }

    private void openAddApplicationBottomSheet() {
        AddApplicationBottomSheet sheet = new AddApplicationBottomSheet();
        sheet.setOnApplicationAddedListener(application -> {
            masterApplicationsList.add(0, application);

            // Switch to corresponding tab
            if ("Screening".equalsIgnoreCase(application.getStatus())) {
                selectedStatusTab = 1;
            } else if ("Interview".equalsIgnoreCase(application.getStatus())) {
                selectedStatusTab = 2;
            } else if ("Offer".equalsIgnoreCase(application.getStatus())) {
                selectedStatusTab = 3;
            } else {
                selectedStatusTab = 0;
            }
            updateStatusTabsUi();
            refreshAllData();
        });
        sheet.show(getChildFragmentManager(), "add_application_bottom_sheet");
    }

    private void refreshAllData() {
        updateStatisticsAndTabCounts();
        applyFiltersAndRefreshList();
    }

    private void updateStatisticsAndTabCounts() {
        if (binding == null) {
            return;
        }

        int total = masterApplicationsList.size();
        int appliedCount = 0;
        int screeningCount = 0;
        int interviewCount = 0;
        int offerCount = 0;
        int pendingFollowUps = 0;

        for (ApplicationModel app : masterApplicationsList) {
            String status = app.getStatus();
            if ("Screening".equalsIgnoreCase(status)) {
                screeningCount++;
            } else if ("Interview".equalsIgnoreCase(status)) {
                interviewCount++;
            } else if ("Offer".equalsIgnoreCase(status)) {
                offerCount++;
            } else {
                appliedCount++;
            }

            if (app.getFollowUpDate() != null && !app.getFollowUpDate().isEmpty()) {
                pendingFollowUps++;
            }
        }

        // Update statistics header
        binding.includeApplicationStatistics.tvStatTotal.setText(getString(R.string.app_tracker_stat_total_fmt, total));
        binding.includeApplicationStatistics.tvStatInterviews.setText(getString(R.string.app_tracker_stat_interviews_fmt, interviewCount));
        binding.includeApplicationStatistics.tvStatOffers.setText(getString(R.string.app_tracker_stat_offers_fmt, offerCount));
        binding.includeApplicationStatistics.tvStatPending.setText(getString(R.string.app_tracker_stat_pending_fmt, pendingFollowUps));

        // Update tab titles
        binding.tvTabApplied.setText("Applied (" + appliedCount + ")");
        binding.tvTabScreening.setText("Screening (" + screeningCount + ")");
        binding.tvTabInterview.setText("Interview (" + interviewCount + ")");
        binding.tvTabOffer.setText("Offer (" + offerCount + ")");

        binding.tvAppsCountTitle.setText(getString(R.string.app_tracker_apps_count_fmt, total));
    }

    private void applyFiltersAndRefreshList() {
        if (binding == null || adapter == null) {
            return;
        }

        String targetTabStatus = getStatusForTab(selectedStatusTab);
        List<ApplicationModel> filteredList = new ArrayList<>();

        for (ApplicationModel app : masterApplicationsList) {
            // Check status tab match
            boolean matchesTab = app.getStatus().equalsIgnoreCase(targetTabStatus);

            // Check status filter dropdown match
            boolean matchesFilter = (selectedStatusFilterIndex == 0)
                    || app.getStatus().equalsIgnoreCase(STATUS_FILTER_OPTIONS.get(selectedStatusFilterIndex));

            // Check search query match
            boolean matchesQuery = filterQuery.isEmpty()
                    || app.getCompany().toLowerCase(Locale.US).contains(filterQuery)
                    || app.getPosition().toLowerCase(Locale.US).contains(filterQuery);

            if (matchesTab && matchesFilter && matchesQuery) {
                filteredList.add(app);
            }
        }

        adapter.setItems(filteredList);

        boolean isEmpty = filteredList.isEmpty();
        binding.rvApplicationsList.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.includeApplicationEmptyState.llAppEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    @NonNull
    private static String getStatusForTab(int tabIndex) {
        switch (tabIndex) {
            case 1:
                return "Screening";
            case 2:
                return "Interview";
            case 3:
                return "Offer";
            case 0:
            default:
                return "Applied";
        }
    }

    @Override
    public void onDestroyView() {
        binding = null;
        adapter = null;
        super.onDestroyView();
    }
}
