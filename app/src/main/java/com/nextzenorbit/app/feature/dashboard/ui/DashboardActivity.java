package com.nextzenorbit.app.feature.dashboard.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.snackbar.Snackbar;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.ThemeManager;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ActivityDashboardBinding;
import com.nextzenorbit.app.databinding.ItemDashboardDrawerMenuBinding;
import com.nextzenorbit.app.feature.dashboard.model.DashboardDrawerItem;
import com.nextzenorbit.app.feature.dashboard.model.DashboardDrawerItem.BadgeType;
import com.nextzenorbit.app.feature.profile.ui.ProfileFragment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Main candidate dashboard Activity hosting the left-side navigation drawer,
 * fixed top header, scrollable {@link DashboardFragment}, {@link ProfileFragment},
 * {@link CoverLetterFragment}, {@link GeneratedCoverLetterFragment},
 * {@link JobAnalyzerFragment}, {@link JobAnalysisResultsFragment},
 * {@link SettingsFragment}, {@link SubscriptionFragment}, {@link MessagesFragment},
 * {@link JobSearchFragment}, {@link JobSearchResultsFragment}, {@link AutoApplyQueueFragment},
 * {@link ApplicationsFragment}, {@link OfferCompareFragment}, {@link MyResumesFragment},
 * and fixed three-item bottom navigation.
 */
public class DashboardActivity extends AppCompatActivity
        implements DashboardFragment.OnDashboardActionListener,
        ProfileFragment.OnProfileActionListener {

    private static final String KEY_SELECTED_DRAWER_ITEM_ID = "dashboard_selected_drawer_item_id";
    private static final String KEY_SELECTED_BOTTOM_TAB = "dashboard_selected_bottom_tab";
    private static final String TAG_DASHBOARD_FRAGMENT = "dashboard_content_fragment";
    private static final String TAG_PROFILE_FRAGMENT = "profile_content_fragment";
    private static final String TAG_COVER_LETTER_FRAGMENT = "cover_letter_content_fragment";
    private static final String TAG_GENERATED_COVER_LETTER_FRAGMENT = "generated_cover_letter_content_fragment";
    private static final String TAG_JOB_ANALYZER_FRAGMENT = "job_analyzer_content_fragment";
    private static final String TAG_JOB_ANALYSIS_RESULTS_FRAGMENT = "job_analysis_results_content_fragment";
    private static final String TAG_SETTINGS_FRAGMENT = "settings_content_fragment";
    private static final String TAG_SUBSCRIPTION_FRAGMENT = "subscription_content_fragment";
    private static final String TAG_MESSAGES_FRAGMENT = "messages_content_fragment";
    private static final String TAG_JOB_SEARCH_FRAGMENT = "job_search_content_fragment";
    private static final String TAG_JOB_SEARCH_RESULTS_FRAGMENT = "job_search_results_content_fragment";
    private static final String TAG_AUTO_APPLY_QUEUE_FRAGMENT = "auto_apply_queue_content_fragment";
    private static final String TAG_APPLICATIONS_FRAGMENT = "applications_content_fragment";
    private static final String TAG_OFFER_COMPARE_FRAGMENT = "offer_compare_content_fragment";
    private static final String TAG_MY_RESUMES_FRAGMENT = "my_resumes_content_fragment";

    private static final int TAB_DASHBOARD = 0;
    private static final int TAB_INBOX = 1;
    private static final int TAB_PROFILE = 2;
    private static final float DRAWER_WIDTH_FRACTION = 0.82f;
    private static final float PRESS_SCALE = 0.96f;
    private static final int NO_DRAWER_SELECTION = -1;
    private static final long BOTTOM_NAV_SLIDE_DURATION_MS = 230L;

    private static final int ITEM_MY_RESUMES = 1;
    private static final int ITEM_COVER_LETTER = 2;
    private static final int ITEM_JOB_ANALYZER = 3;
    private static final int ITEM_JOB_SEARCH = 4;
    private static final int ITEM_APPLICATIONS = 5;
    private static final int ITEM_MESSAGES = 6;
    private static final int ITEM_LINKEDIN = 7;
    private static final int ITEM_OFFER_COMPARE = 8;
    private static final int ITEM_MOCK_INTERVIEW = 9;
    private static final int ITEM_CAREERS = 10;
    private static final int ITEM_SUBSCRIPTION = 11;
    private static final int ITEM_SETTINGS = 12;
    private static final int ITEM_GENERATED_COVER_LETTER = 13;
    private static final int ITEM_JOB_ANALYSIS_RESULTS = 14;
    private static final int ITEM_JOB_SEARCH_RESULTS = 15;
    private static final int ITEM_AUTO_APPLY_QUEUE = 16;

    private enum ScreenMode {
        DASHBOARD,
        PROFILE,
        MENU_DESTINATION
    }

    private ActivityDashboardBinding binding;
    private final List<DrawerRowHolder> drawerRowHolders = new ArrayList<>();
    private int selectedDrawerItemId = NO_DRAWER_SELECTION;
    private int selectedBottomTab = TAB_DASHBOARD;
    @Nullable
    private Snackbar activeSnackbar;
    @Nullable
    private OnBackPressedCallback drawerBackCallback;

    @Nullable
    private ValueAnimator activeBottomNavAnimator;
    @Nullable
    private ValueAnimator activeBottomNavColorAnimator;

    /**
     * Launches the candidate dashboard with single-top guard.
     */
    public static void start(@NonNull Context context) {
        Intent intent = new Intent(context, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);

        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiUtils.configureEdgeToEdge(this, binding.getRoot());

        if (savedInstanceState != null) {
            selectedDrawerItemId = savedInstanceState.getInt(
                    KEY_SELECTED_DRAWER_ITEM_ID,
                    NO_DRAWER_SELECTION
            );
            selectedBottomTab = savedInstanceState.getInt(
                    KEY_SELECTED_BOTTOM_TAB,
                    TAB_DASHBOARD
            );
        }

        configureDrawerWidth();
        applyWindowInsets();
        setupHeader();
        setupNavigationDrawer();
        setupBottomNavigation();
        setupBackNavigation();
        ensureFragments();
        displayScreen(selectedBottomTab, selectedDrawerItemId, false);
    }

    private void configureDrawerWidth() {
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int maxDrawerWidth = getResources().getDimensionPixelSize(R.dimen.dashboard_drawer_max_width);
        int targetWidth = Math.min(Math.round(screenWidth * DRAWER_WIDTH_FRACTION), maxDrawerWidth);

        View drawerRoot = binding.includeDashboardDrawer.dashboardDrawerContainer;
        ViewGroup.LayoutParams params = drawerRoot.getLayoutParams();
        if (params != null && params.width != targetWidth) {
            params.width = targetWidth;
            drawerRoot.setLayoutParams(params);
        }
    }

    private void applyWindowInsets() {
        final View headerView = binding.includeDashboardHeader.dashboardHeaderContainer;
        final int headerStart = headerView.getPaddingStart();
        final int headerTop = headerView.getPaddingTop();
        final int headerEnd = headerView.getPaddingEnd();
        final int headerBottom = headerView.getPaddingBottom();

        final View bottomNavView = binding.includeDashboardBottomNavigation.dashboardBottomNavContainer;
        final int bottomNavStart = bottomNavView.getPaddingStart();
        final int bottomNavTop = bottomNavView.getPaddingTop();
        final int bottomNavEnd = bottomNavView.getPaddingEnd();
        final int bottomNavBottom = bottomNavView.getPaddingBottom();

        final View drawerHeader = binding.includeDashboardDrawer.llDrawerHeader;
        final int drawerHeaderStart = drawerHeader.getPaddingStart();
        final int drawerHeaderTop = drawerHeader.getPaddingTop();
        final int drawerHeaderEnd = drawerHeader.getPaddingEnd();
        final int drawerHeaderBottom = drawerHeader.getPaddingBottom();

        final View drawerScrollContent = binding.includeDashboardDrawer.llDrawerScrollContent;
        final int drawerContentStart = drawerScrollContent.getPaddingStart();
        final int drawerContentTop = drawerScrollContent.getPaddingTop();
        final int drawerContentEnd = drawerScrollContent.getPaddingEnd();
        final int drawerContentBottom = drawerScrollContent.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.drawerLayout, (view, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            headerView.setPaddingRelative(
                    headerStart + sysInsets.left,
                    headerTop + sysInsets.top,
                    headerEnd + sysInsets.right,
                    headerBottom
            );

            bottomNavView.setPaddingRelative(
                    bottomNavStart + sysInsets.left,
                    bottomNavTop,
                    bottomNavEnd + sysInsets.right,
                    bottomNavBottom + sysInsets.bottom
            );

            drawerHeader.setPaddingRelative(
                    drawerHeaderStart + sysInsets.left,
                    drawerHeaderTop + sysInsets.top,
                    drawerHeaderEnd,
                    drawerHeaderBottom
            );

            drawerScrollContent.setPaddingRelative(
                    drawerContentStart + sysInsets.left,
                    drawerContentTop,
                    drawerContentEnd,
                    drawerContentBottom + sysInsets.bottom
            );

            return windowInsets;
        });
    }

    private void setupHeader() {
        View menuButton = binding.includeDashboardHeader.btnDashboardMenu;
        UiUtils.attachPressScaleFeedback(menuButton, PRESS_SCALE);
        menuButton.setOnClickListener(v -> binding.drawerLayout.openDrawer(GravityCompat.START));

        View messageButton = binding.includeDashboardHeader.btnDashboardNotifications;
        binding.includeDashboardHeader.ivDashboardNotifications.setImageResource(R.drawable.ic_chat_bubble_outline);
        binding.includeDashboardHeader.viewNotificationDot.setVisibility(View.GONE);
        UiUtils.attachPressScaleFeedback(messageButton, PRESS_SCALE);
        messageButton.setOnClickListener(
                v -> displayScreen(selectedBottomTab, ITEM_MESSAGES, false)
        );
    }

    private void setupNavigationDrawer() {
        binding.drawerLayout.setScrimColor(
                ContextCompat.getColor(this, R.color.dashboard_drawer_scrim)
        );

        View closeButton = binding.includeDashboardDrawer.btnDrawerClose;
        UiUtils.attachPressScaleFeedback(closeButton, PRESS_SCALE);
        closeButton.setOnClickListener(v -> binding.drawerLayout.closeDrawer(GravityCompat.START));

        binding.drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
                if (drawerBackCallback != null) {
                    drawerBackCallback.setEnabled(true);
                }
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                // Keep enabled for back navigation
            }
        });

        populateDrawerItems();
        updateDrawerSelectionUi();
    }

    private void populateDrawerItems() {
        drawerRowHolders.clear();
        LayoutInflater inflater = LayoutInflater.from(this);

        LinearLayout mainContainer = binding.includeDashboardDrawer.llDrawerMainItems;
        mainContainer.removeAllViews();
        for (DashboardDrawerItem item : createMainDrawerItems()) {
            addDrawerRow(inflater, mainContainer, item);
        }

        LinearLayout accountContainer = binding.includeDashboardDrawer.llDrawerAccountItems;
        accountContainer.removeAllViews();
        for (DashboardDrawerItem item : createAccountDrawerItems()) {
            addDrawerRow(inflater, accountContainer, item);
        }
    }

    private void addDrawerRow(
            @NonNull LayoutInflater inflater,
            @NonNull LinearLayout parent,
            @NonNull DashboardDrawerItem item
    ) {
        ItemDashboardDrawerMenuBinding rowBinding =
                ItemDashboardDrawerMenuBinding.inflate(inflater, parent, false);

        rowBinding.ivDrawerItemIcon.setImageResource(item.getIconRes());
        rowBinding.tvDrawerItemTitle.setText(item.getTitleRes());
        configureDrawerBadge(rowBinding, item.getBadgeType());

        rowBinding.llDrawerItemRoot.setOnClickListener(v -> onDrawerMenuItemClicked(item));
        parent.addView(rowBinding.getRoot());
        drawerRowHolders.add(new DrawerRowHolder(item.getId(), rowBinding));
    }

    private void configureDrawerBadge(
            @NonNull ItemDashboardDrawerMenuBinding rowBinding,
            @NonNull BadgeType badgeType
    ) {
        if (badgeType == BadgeType.AI) {
            rowBinding.tvDrawerItemBadge.setVisibility(View.VISIBLE);
            rowBinding.tvDrawerItemBadge.setText(R.string.badge_ai);
            rowBinding.tvDrawerItemBadge.setBackgroundResource(R.drawable.bg_dashboard_badge_ai);
            rowBinding.tvDrawerItemBadge.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else if (badgeType == BadgeType.NEW) {
            rowBinding.tvDrawerItemBadge.setVisibility(View.VISIBLE);
            rowBinding.tvDrawerItemBadge.setText(R.string.badge_new);
            rowBinding.tvDrawerItemBadge.setBackgroundResource(R.drawable.bg_dashboard_badge_new);
            rowBinding.tvDrawerItemBadge.setTextColor(
                    ContextCompat.getColor(this, R.color.brand_secondary)
            );
        } else {
            rowBinding.tvDrawerItemBadge.setVisibility(View.GONE);
        }
    }

    private void onDrawerMenuItemClicked(@NonNull DashboardDrawerItem item) {
        if (item.getId() == ITEM_MY_RESUMES) {
            displayScreen(selectedBottomTab, ITEM_MY_RESUMES, false);
        } else if (item.getId() == ITEM_COVER_LETTER) {
            displayScreen(selectedBottomTab, ITEM_COVER_LETTER, false);
        } else if (item.getId() == ITEM_JOB_ANALYZER) {
            displayScreen(selectedBottomTab, ITEM_JOB_ANALYZER, false);
        } else if (item.getId() == ITEM_JOB_SEARCH) {
            displayScreen(selectedBottomTab, ITEM_JOB_SEARCH, false);
        } else if (item.getId() == ITEM_APPLICATIONS) {
            displayScreen(selectedBottomTab, ITEM_APPLICATIONS, false);
        } else if (item.getId() == ITEM_OFFER_COMPARE) {
            displayScreen(selectedBottomTab, ITEM_OFFER_COMPARE, false);
        } else if (item.getId() == ITEM_SETTINGS) {
            displayScreen(selectedBottomTab, ITEM_SETTINGS, false);
        } else if (item.getId() == ITEM_SUBSCRIPTION) {
            displayScreen(selectedBottomTab, ITEM_SUBSCRIPTION, false);
        } else {
            if (isMenuDestinationActive()) {
                displayScreen(selectedBottomTab, item.getId(), false);
            } else {
                selectedDrawerItemId = item.getId();
                updateDrawerSelectionUi();
                if (binding != null && binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                }
            }
            String title = getString(item.getTitleRes());
            showPlaceholderMessage(getString(R.string.msg_dashboard_destination_placeholder, title));
        }
    }

    private void updateDrawerSelectionUi() {
        ColorStateList accentTint = ContextCompat.getColorStateList(this, R.color.brand_secondary);
        ColorStateList neutralIconTint =
                ContextCompat.getColorStateList(this, R.color.home_text_secondary);
        int selectedTextColor = ContextCompat.getColor(this, R.color.brand_secondary);
        int normalTextColor = ContextCompat.getColor(this, R.color.home_text_primary);

        for (DrawerRowHolder holder : drawerRowHolders) {
            boolean isSelected = holder.itemId == selectedDrawerItemId;
            ItemDashboardDrawerMenuBinding row = holder.binding;

            row.llDrawerItemRoot.setBackgroundResource(
                    isSelected
                            ? R.drawable.bg_dashboard_drawer_item_selected
                            : R.drawable.bg_dashboard_drawer_item_ripple
            );
            ImageViewCompat.setImageTintList(
                    row.ivDrawerItemIcon,
                    isSelected ? accentTint : neutralIconTint
            );
            row.tvDrawerItemTitle.setTextColor(isSelected ? selectedTextColor : normalTextColor);
            row.tvDrawerItemTitle.setTypeface(
                    null,
                    isSelected ? Typeface.BOLD : Typeface.NORMAL
            );
        }
    }

    private void setupBottomNavigation() {
        View dashboardItem = binding.includeDashboardBottomNavigation.navItemDashboard;
        View inboxItem = binding.includeDashboardBottomNavigation.navItemInbox;
        View profileItem = binding.includeDashboardBottomNavigation.navItemProfile;

        UiUtils.attachPressScaleFeedback(dashboardItem, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(inboxItem, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(profileItem, PRESS_SCALE);

        dashboardItem.setOnClickListener(v -> selectBottomTab(TAB_DASHBOARD));

        inboxItem.setOnClickListener(v -> openNotificationsBottomSheet());

        profileItem.setOnClickListener(v -> selectBottomTab(TAB_PROFILE));
    }

    private void openNotificationsBottomSheet() {
        if (getSupportFragmentManager().findFragmentByTag("notifications_bottom_sheet") != null) {
            return;
        }
        NotificationsBottomSheet sheet = new NotificationsBottomSheet();
        sheet.show(getSupportFragmentManager(), "notifications_bottom_sheet");
    }

    private void ensureFragments() {
        FragmentManager fm = getSupportFragmentManager();
        DashboardFragment dashFrag = (DashboardFragment) fm.findFragmentByTag(TAG_DASHBOARD_FRAGMENT);
        ProfileFragment profFrag = (ProfileFragment) fm.findFragmentByTag(TAG_PROFILE_FRAGMENT);
        CoverLetterFragment coverFrag = (CoverLetterFragment) fm.findFragmentByTag(TAG_COVER_LETTER_FRAGMENT);
        GeneratedCoverLetterFragment genCoverFrag = (GeneratedCoverLetterFragment) fm.findFragmentByTag(TAG_GENERATED_COVER_LETTER_FRAGMENT);
        JobAnalyzerFragment jobAnalyzerFrag = (JobAnalyzerFragment) fm.findFragmentByTag(TAG_JOB_ANALYZER_FRAGMENT);
        JobAnalysisResultsFragment jobResultsFrag = (JobAnalysisResultsFragment) fm.findFragmentByTag(TAG_JOB_ANALYSIS_RESULTS_FRAGMENT);
        SettingsFragment settingsFrag = (SettingsFragment) fm.findFragmentByTag(TAG_SETTINGS_FRAGMENT);
        SubscriptionFragment subFrag = (SubscriptionFragment) fm.findFragmentByTag(TAG_SUBSCRIPTION_FRAGMENT);
        MessagesFragment messagesFrag = (MessagesFragment) fm.findFragmentByTag(TAG_MESSAGES_FRAGMENT);
        JobSearchFragment jobSearchFrag = (JobSearchFragment) fm.findFragmentByTag(TAG_JOB_SEARCH_FRAGMENT);
        JobSearchResultsFragment searchResultsFrag = (JobSearchResultsFragment) fm.findFragmentByTag(TAG_JOB_SEARCH_RESULTS_FRAGMENT);
        AutoApplyQueueFragment queueFrag = (AutoApplyQueueFragment) fm.findFragmentByTag(TAG_AUTO_APPLY_QUEUE_FRAGMENT);
        ApplicationsFragment applicationsFrag = (ApplicationsFragment) fm.findFragmentByTag(TAG_APPLICATIONS_FRAGMENT);
        OfferCompareFragment offerCompareFrag = (OfferCompareFragment) fm.findFragmentByTag(TAG_OFFER_COMPARE_FRAGMENT);
        MyResumesFragment myResumesFrag = (MyResumesFragment) fm.findFragmentByTag(TAG_MY_RESUMES_FRAGMENT);

        FragmentTransaction ft = fm.beginTransaction();
        if (dashFrag == null) {
            dashFrag = new DashboardFragment();
            ft.add(R.id.dashboard_fragment_container, dashFrag, TAG_DASHBOARD_FRAGMENT);
        }
        if (profFrag == null) {
            profFrag = new ProfileFragment();
            ft.add(R.id.dashboard_fragment_container, profFrag, TAG_PROFILE_FRAGMENT);
        }
        if (coverFrag == null) {
            coverFrag = new CoverLetterFragment();
            ft.add(R.id.dashboard_fragment_container, coverFrag, TAG_COVER_LETTER_FRAGMENT);
        }
        if (genCoverFrag == null) {
            genCoverFrag = new GeneratedCoverLetterFragment();
            ft.add(R.id.dashboard_fragment_container, genCoverFrag, TAG_GENERATED_COVER_LETTER_FRAGMENT);
        }
        if (jobAnalyzerFrag == null) {
            jobAnalyzerFrag = new JobAnalyzerFragment();
            ft.add(R.id.dashboard_fragment_container, jobAnalyzerFrag, TAG_JOB_ANALYZER_FRAGMENT);
        }
        if (jobResultsFrag == null) {
            jobResultsFrag = new JobAnalysisResultsFragment();
            ft.add(R.id.dashboard_fragment_container, jobResultsFrag, TAG_JOB_ANALYSIS_RESULTS_FRAGMENT);
        }
        if (settingsFrag == null) {
            settingsFrag = new SettingsFragment();
            ft.add(R.id.dashboard_fragment_container, settingsFrag, TAG_SETTINGS_FRAGMENT);
        }
        if (subFrag == null) {
            subFrag = new SubscriptionFragment();
            ft.add(R.id.dashboard_fragment_container, subFrag, TAG_SUBSCRIPTION_FRAGMENT);
        }
        if (messagesFrag == null) {
            messagesFrag = new MessagesFragment();
            ft.add(R.id.dashboard_fragment_container, messagesFrag, TAG_MESSAGES_FRAGMENT);
        }
        if (jobSearchFrag == null) {
            jobSearchFrag = new JobSearchFragment();
            ft.add(R.id.dashboard_fragment_container, jobSearchFrag, TAG_JOB_SEARCH_FRAGMENT);
        }
        if (searchResultsFrag == null) {
            searchResultsFrag = new JobSearchResultsFragment();
            ft.add(R.id.dashboard_fragment_container, searchResultsFrag, TAG_JOB_SEARCH_RESULTS_FRAGMENT);
        }
        if (queueFrag == null) {
            queueFrag = new AutoApplyQueueFragment();
            ft.add(R.id.dashboard_fragment_container, queueFrag, TAG_AUTO_APPLY_QUEUE_FRAGMENT);
        }
        if (applicationsFrag == null) {
            applicationsFrag = new ApplicationsFragment();
            ft.add(R.id.dashboard_fragment_container, applicationsFrag, TAG_APPLICATIONS_FRAGMENT);
        }
        if (offerCompareFrag == null) {
            offerCompareFrag = new OfferCompareFragment();
            ft.add(R.id.dashboard_fragment_container, offerCompareFrag, TAG_OFFER_COMPARE_FRAGMENT);
        }
        if (myResumesFrag == null) {
            myResumesFrag = new MyResumesFragment();
            ft.add(R.id.dashboard_fragment_container, myResumesFrag, TAG_MY_RESUMES_FRAGMENT);
        }
        ft.commitNow();
    }

    public void openGeneratedCoverLetterScreen() {
        displayScreen(selectedBottomTab, ITEM_GENERATED_COVER_LETTER, false);
    }

    public void openJobAnalysisResultsScreen() {
        displayScreen(selectedBottomTab, ITEM_JOB_ANALYSIS_RESULTS, false);
    }

    public void openJobSearchResultsScreen() {
        displayScreen(selectedBottomTab, ITEM_JOB_SEARCH_RESULTS, false);
    }

    public void openAutoApplyQueueScreen() {
        displayScreen(selectedBottomTab, ITEM_AUTO_APPLY_QUEUE, false);
    }

    private void selectBottomTab(int targetTab) {
        if (binding == null) {
            return;
        }

        if (targetTab == selectedBottomTab && !isMenuDestinationActive()) {
            if (targetTab == TAB_DASHBOARD) {
                DashboardFragment fragment = findDashboardFragment();
                if (fragment != null) {
                    fragment.scrollToTop();
                }
            } else if (targetTab == TAB_PROFILE) {
                ProfileFragment fragment = findProfileFragment();
                if (fragment != null) {
                    fragment.scrollToTop();
                }
            }
            return;
        }

        displayScreen(targetTab, NO_DRAWER_SELECTION, true);
    }

    private void displayScreen(int targetTab, int drawerItemId, boolean animateNavPill) {
        if (binding == null) {
            return;
        }

        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
        }

        int previousTab = selectedBottomTab;
        this.selectedBottomTab = targetTab;
        this.selectedDrawerItemId = drawerItemId;

        updateDrawerSelectionUi();

        ScreenMode mode;
        if (drawerItemId != NO_DRAWER_SELECTION) {
            mode = ScreenMode.MENU_DESTINATION;
        } else if (targetTab == TAB_PROFILE) {
            mode = ScreenMode.PROFILE;
        } else {
            mode = ScreenMode.DASHBOARD;
        }

        applyScreenChrome(mode);

        if (mode != ScreenMode.MENU_DESTINATION) {
            animateBottomNavIndicator(targetTab, previousTab, animateNavPill);
        }

        FragmentManager fm = getSupportFragmentManager();
        DashboardFragment dashFrag = findDashboardFragment();
        ProfileFragment profFrag = findProfileFragment();
        CoverLetterFragment coverFrag = findCoverLetterFragment();
        GeneratedCoverLetterFragment genCoverFrag = findGeneratedCoverLetterFragment();
        JobAnalyzerFragment jobAnalyzerFrag = findJobAnalyzerFragment();
        JobAnalysisResultsFragment jobResultsFrag = findJobAnalysisResultsFragment();
        SettingsFragment settingsFrag = findSettingsFragment();
        SubscriptionFragment subFrag = findSubscriptionFragment();
        MessagesFragment messagesFrag = findMessagesFragment();
        JobSearchFragment jobSearchFrag = findJobSearchFragment();
        JobSearchResultsFragment searchResultsFrag = findJobSearchResultsFragment();
        AutoApplyQueueFragment queueFrag = findAutoApplyQueueFragment();
        ApplicationsFragment applicationsFrag = findApplicationsFragment();
        OfferCompareFragment offerCompareFrag = findOfferCompareFragment();
        MyResumesFragment myResumesFrag = findMyResumesFragment();

        Fragment activeFrag;
        if (drawerItemId == ITEM_MY_RESUMES) {
            activeFrag = myResumesFrag;
        } else if (drawerItemId == ITEM_OFFER_COMPARE) {
            activeFrag = offerCompareFrag;
        } else if (drawerItemId == ITEM_APPLICATIONS) {
            activeFrag = applicationsFrag;
        } else if (drawerItemId == ITEM_AUTO_APPLY_QUEUE) {
            activeFrag = queueFrag;
        } else if (drawerItemId == ITEM_JOB_SEARCH_RESULTS) {
            activeFrag = searchResultsFrag;
        } else if (drawerItemId == ITEM_JOB_SEARCH) {
            activeFrag = jobSearchFrag;
        } else if (drawerItemId == ITEM_MESSAGES) {
            activeFrag = messagesFrag;
        } else if (drawerItemId == ITEM_SUBSCRIPTION) {
            activeFrag = subFrag;
        } else if (drawerItemId == ITEM_SETTINGS) {
            activeFrag = settingsFrag;
        } else if (drawerItemId == ITEM_JOB_ANALYSIS_RESULTS) {
            activeFrag = jobResultsFrag;
        } else if (drawerItemId == ITEM_JOB_ANALYZER) {
            activeFrag = jobAnalyzerFrag;
        } else if (drawerItemId == ITEM_GENERATED_COVER_LETTER) {
            activeFrag = genCoverFrag;
        } else if (drawerItemId == ITEM_COVER_LETTER) {
            activeFrag = coverFrag;
        } else if (targetTab == TAB_PROFILE) {
            activeFrag = profFrag;
        } else {
            activeFrag = dashFrag;
        }

        if (activeFrag == null) {
            return;
        }

        FragmentTransaction ft = fm.beginTransaction();

        if (dashFrag != null && dashFrag != activeFrag) {
            ft.hide(dashFrag);
            if (dashFrag.getView() != null) {
                dashFrag.getView().setAlpha(1.0f);
                dashFrag.getView().setTranslationY(0f);
            }
        }
        if (profFrag != null && profFrag != activeFrag) {
            ft.hide(profFrag);
            if (profFrag.getView() != null) {
                profFrag.getView().setAlpha(1.0f);
                profFrag.getView().setTranslationY(0f);
            }
        }
        if (coverFrag != null && coverFrag != activeFrag) {
            ft.hide(coverFrag);
            if (coverFrag.getView() != null) {
                coverFrag.getView().setAlpha(1.0f);
                coverFrag.getView().setTranslationY(0f);
            }
        }
        if (genCoverFrag != null && genCoverFrag != activeFrag) {
            ft.hide(genCoverFrag);
            if (genCoverFrag.getView() != null) {
                genCoverFrag.getView().setAlpha(1.0f);
                genCoverFrag.getView().setTranslationY(0f);
            }
        }
        if (jobAnalyzerFrag != null && jobAnalyzerFrag != activeFrag) {
            ft.hide(jobAnalyzerFrag);
            if (jobAnalyzerFrag.getView() != null) {
                jobAnalyzerFrag.getView().setAlpha(1.0f);
                jobAnalyzerFrag.getView().setTranslationY(0f);
            }
        }
        if (jobResultsFrag != null && jobResultsFrag != activeFrag) {
            ft.hide(jobResultsFrag);
            if (jobResultsFrag.getView() != null) {
                jobResultsFrag.getView().setAlpha(1.0f);
                jobResultsFrag.getView().setTranslationY(0f);
            }
        }
        if (settingsFrag != null && settingsFrag != activeFrag) {
            ft.hide(settingsFrag);
            if (settingsFrag.getView() != null) {
                settingsFrag.getView().setAlpha(1.0f);
                settingsFrag.getView().setTranslationY(0f);
            }
        }
        if (subFrag != null && subFrag != activeFrag) {
            ft.hide(subFrag);
            if (subFrag.getView() != null) {
                subFrag.getView().setAlpha(1.0f);
                subFrag.getView().setTranslationY(0f);
            }
        }
        if (messagesFrag != null && messagesFrag != activeFrag) {
            ft.hide(messagesFrag);
            if (messagesFrag.getView() != null) {
                messagesFrag.getView().setAlpha(1.0f);
                messagesFrag.getView().setTranslationY(0f);
            }
        }
        if (jobSearchFrag != null && jobSearchFrag != activeFrag) {
            ft.hide(jobSearchFrag);
            if (jobSearchFrag.getView() != null) {
                jobSearchFrag.getView().setAlpha(1.0f);
                jobSearchFrag.getView().setTranslationY(0f);
            }
        }
        if (searchResultsFrag != null && searchResultsFrag != activeFrag) {
            ft.hide(searchResultsFrag);
            if (searchResultsFrag.getView() != null) {
                searchResultsFrag.getView().setAlpha(1.0f);
                searchResultsFrag.getView().setTranslationY(0f);
            }
        }
        if (queueFrag != null && queueFrag != activeFrag) {
            ft.hide(queueFrag);
            if (queueFrag.getView() != null) {
                queueFrag.getView().setAlpha(1.0f);
                queueFrag.getView().setTranslationY(0f);
            }
        }
        if (applicationsFrag != null && applicationsFrag != activeFrag) {
            ft.hide(applicationsFrag);
            if (applicationsFrag.getView() != null) {
                applicationsFrag.getView().setAlpha(1.0f);
                applicationsFrag.getView().setTranslationY(0f);
            }
        }
        if (offerCompareFrag != null && offerCompareFrag != activeFrag) {
            ft.hide(offerCompareFrag);
            if (offerCompareFrag.getView() != null) {
                offerCompareFrag.getView().setAlpha(1.0f);
                offerCompareFrag.getView().setTranslationY(0f);
            }
        }
        if (myResumesFrag != null && myResumesFrag != activeFrag) {
            ft.hide(myResumesFrag);
            if (myResumesFrag.getView() != null) {
                myResumesFrag.getView().setAlpha(1.0f);
                myResumesFrag.getView().setTranslationY(0f);
            }
        }

        ft.show(activeFrag);
        if (activeFrag.getView() != null) {
            activeFrag.getView().setAlpha(1.0f);
            activeFrag.getView().setTranslationY(0f);
            activeFrag.getView().setVisibility(View.VISIBLE);
        }
        ft.commitNowAllowingStateLoss();
    }

    private void applyScreenChrome(@NonNull ScreenMode mode) {
        if (binding == null) {
            return;
        }

        View headerContainer = binding.includeDashboardHeader.dashboardHeaderContainer;
        View btnMenu = binding.includeDashboardHeader.btnDashboardMenu;
        View btnNotifications = binding.includeDashboardHeader.btnDashboardNotifications;
        View bottomNavContainer = binding.includeDashboardBottomNavigation.dashboardBottomNavContainer;

        switch (mode) {
            case DASHBOARD:
                headerContainer.setVisibility(View.VISIBLE);
                headerContainer.setAlpha(1.0f);
                btnMenu.setVisibility(View.VISIBLE);
                btnNotifications.setVisibility(View.VISIBLE);
                alignHeaderLogo(false);

                bottomNavContainer.setVisibility(View.VISIBLE);
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
                break;

            case PROFILE:
                headerContainer.setVisibility(View.GONE);
                bottomNavContainer.setVisibility(View.VISIBLE);
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
                break;

            case MENU_DESTINATION:
                headerContainer.setVisibility(View.VISIBLE);
                headerContainer.setAlpha(1.0f);
                btnMenu.setVisibility(View.VISIBLE);
                btnNotifications.setVisibility(View.GONE);
                alignHeaderLogo(true);

                bottomNavContainer.setVisibility(View.GONE);
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
                break;
        }
    }

    private void alignHeaderLogo(boolean alignedToRight) {
        if (binding == null) {
            return;
        }
        ConstraintLayout headerLayout = binding.includeDashboardHeader.dashboardHeaderContainer;
        ConstraintSet set = new ConstraintSet();
        set.clone(headerLayout);

        if (alignedToRight) {
            set.clear(R.id.iv_dashboard_brand_logo, ConstraintSet.START);
            set.connect(R.id.iv_dashboard_brand_logo, ConstraintSet.START, R.id.btn_dashboard_menu, ConstraintSet.END, 0);
            set.connect(R.id.iv_dashboard_brand_logo, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 0);
            set.setHorizontalBias(R.id.iv_dashboard_brand_logo, 1.0f);
        } else {
            set.connect(R.id.iv_dashboard_brand_logo, ConstraintSet.START, R.id.btn_dashboard_menu, ConstraintSet.END, 0);
            set.connect(R.id.iv_dashboard_brand_logo, ConstraintSet.END, R.id.btn_dashboard_notifications, ConstraintSet.START, 0);
            set.setHorizontalBias(R.id.iv_dashboard_brand_logo, 0.5f);
        }
        set.applyTo(headerLayout);
    }

    private static float getRelativeX(@NonNull View view, @NonNull View parent) {
        float x = 0;
        View current = view;
        while (current != null && current != parent) {
            x += current.getLeft();
            if (current.getParent() instanceof View) {
                current = (View) current.getParent();
            } else {
                break;
            }
        }
        return x;
    }

    private static float getRelativeY(@NonNull View view, @NonNull View parent) {
        float y = 0;
        View current = view;
        while (current != null && current != parent) {
            y += current.getTop();
            if (current.getParent() instanceof View) {
                current = (View) current.getParent();
            } else {
                break;
            }
        }
        return y;
    }

    private void animateBottomNavIndicator(int activeTab, int previousTab, boolean animate) {
        if (binding == null) {
            return;
        }
        View indicator = binding.includeDashboardBottomNavigation.viewNavSelectionIndicator;
        View itemsRoot = binding.includeDashboardBottomNavigation.flBottomNavItemsRoot;
        View targetPill = getPillForTab(activeTab);

        if (targetPill == null || indicator == null || itemsRoot == null) {
            return;
        }

        if (activeBottomNavAnimator != null) {
            activeBottomNavAnimator.cancel();
            activeBottomNavAnimator = null;
        }

        Runnable updateBounds = () -> {
            if (binding == null) {
                return;
            }
            int width = targetPill.getWidth();
            int height = targetPill.getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }

            ViewGroup.LayoutParams params = indicator.getLayoutParams();
            if (params.width != width || params.height != height) {
                params.width = width;
                params.height = height;
                indicator.setLayoutParams(params);
            }

            float targetX = getRelativeX(targetPill, itemsRoot);
            float targetY = getRelativeY(targetPill, itemsRoot);

            indicator.setY(targetY);

            if (!animate || !UiUtils.areAnimationsEnabled(DashboardActivity.this)) {
                indicator.setX(targetX);
                indicator.setVisibility(View.VISIBLE);
            } else {
                float startX = indicator.getX();
                if (indicator.getVisibility() != View.VISIBLE || startX <= 0f) {
                    startX = targetX;
                    indicator.setX(targetX);
                }
                indicator.setVisibility(View.VISIBLE);

                ValueAnimator anim = ValueAnimator.ofFloat(startX, targetX);
                anim.setDuration(BOTTOM_NAV_SLIDE_DURATION_MS);
                anim.setInterpolator(UiUtils.EASE_IN_OUT_INTERPOLATOR);
                anim.addUpdateListener(animation -> {
                    if (binding != null) {
                        indicator.setX((float) animation.getAnimatedValue());
                    }
                });
                anim.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        activeBottomNavAnimator = null;
                    }
                });
                activeBottomNavAnimator = anim;
                anim.start();
            }
        };

        if (targetPill.getWidth() > 0) {
            updateBounds.run();
        } else {
            targetPill.post(updateBounds);
        }

        animateBottomNavColors(activeTab, previousTab, animate);
    }

    private void animateBottomNavColors(int newTab, int oldTab, boolean animate) {
        int activeColor = ContextCompat.getColor(this, R.color.brand_secondary);
        int inactiveColor = ContextCompat.getColor(this, R.color.home_text_secondary);

        if (activeBottomNavColorAnimator != null) {
            activeBottomNavColorAnimator.cancel();
            activeBottomNavColorAnimator = null;
        }

        if (!animate || !UiUtils.areAnimationsEnabled(this) || oldTab == newTab) {
            for (int tab = 0; tab <= 2; tab++) {
                boolean isSelected = (tab == newTab);
                ImageView icon = getIconForTab(tab);
                TextView label = getLabelForTab(tab);
                int color = isSelected ? activeColor : inactiveColor;
                if (icon != null) {
                    ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(color));
                }
                if (label != null) {
                    label.setTextColor(color);
                    label.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
                }
            }
            return;
        }

        ImageView oldIcon = getIconForTab(oldTab);
        TextView oldLabel = getLabelForTab(oldTab);
        ImageView newIcon = getIconForTab(newTab);
        TextView newLabel = getLabelForTab(newTab);

        if (oldLabel != null) {
            oldLabel.setTypeface(null, Typeface.NORMAL);
        }
        if (newLabel != null) {
            newLabel.setTypeface(null, Typeface.BOLD);
        }

        ValueAnimator colorAnim = ValueAnimator.ofFloat(0f, 1f);
        colorAnim.setDuration(BOTTOM_NAV_SLIDE_DURATION_MS);
        colorAnim.setInterpolator(UiUtils.EASE_IN_OUT_INTERPOLATOR);
        colorAnim.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();
            int fromActiveToInactive = blendColors(activeColor, inactiveColor, fraction);
            int fromInactiveToActive = blendColors(inactiveColor, activeColor, fraction);

            if (oldIcon != null) {
                ImageViewCompat.setImageTintList(oldIcon, ColorStateList.valueOf(fromActiveToInactive));
            }
            if (oldLabel != null) {
                oldLabel.setTextColor(fromActiveToInactive);
            }

            if (newIcon != null) {
                ImageViewCompat.setImageTintList(newIcon, ColorStateList.valueOf(fromInactiveToActive));
            }
            if (newLabel != null) {
                newLabel.setTextColor(fromInactiveToActive);
            }
        });
        colorAnim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                activeBottomNavColorAnimator = null;
            }
        });

        activeBottomNavColorAnimator = colorAnim;
        colorAnim.start();
    }

    private static int blendColors(int fromColor, int toColor, float ratio) {
        float inverseRatio = 1f - ratio;
        float r = Color.red(fromColor) * inverseRatio + Color.red(toColor) * ratio;
        float g = Color.green(fromColor) * inverseRatio + Color.green(toColor) * ratio;
        float b = Color.blue(fromColor) * inverseRatio + Color.blue(toColor) * ratio;
        float a = Color.alpha(fromColor) * inverseRatio + Color.alpha(toColor) * ratio;
        return Color.argb((int) a, (int) r, (int) g, (int) b);
    }

    private boolean isMenuDestinationActive() {
        return selectedDrawerItemId != NO_DRAWER_SELECTION;
    }

    private boolean isCoverLetterActive() {
        return selectedDrawerItemId == ITEM_COVER_LETTER;
    }

    @Nullable
    private View getPillForTab(int tab) {
        if (binding == null) {
            return null;
        }
        switch (tab) {
            case TAB_DASHBOARD:
                return binding.includeDashboardBottomNavigation.llNavPillDashboard;
            case TAB_INBOX:
                return binding.includeDashboardBottomNavigation.llNavPillInbox;
            case TAB_PROFILE:
                return binding.includeDashboardBottomNavigation.llNavPillProfile;
            default:
                return null;
        }
    }

    @Nullable
    private ImageView getIconForTab(int tab) {
        if (binding == null) {
            return null;
        }
        switch (tab) {
            case TAB_DASHBOARD:
                return binding.includeDashboardBottomNavigation.ivNavDashboard;
            case TAB_INBOX:
                return binding.includeDashboardBottomNavigation.ivNavInbox;
            case TAB_PROFILE:
                return binding.includeDashboardBottomNavigation.ivNavProfile;
            default:
                return null;
        }
    }

    @Nullable
    private TextView getLabelForTab(int tab) {
        if (binding == null) {
            return null;
        }
        switch (tab) {
            case TAB_DASHBOARD:
                return binding.includeDashboardBottomNavigation.tvNavDashboard;
            case TAB_INBOX:
                return binding.includeDashboardBottomNavigation.tvNavInbox;
            case TAB_PROFILE:
                return binding.includeDashboardBottomNavigation.tvNavProfile;
            default:
                return null;
        }
    }

    private void setupBackNavigation() {
        drawerBackCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding != null && binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                } else if (selectedDrawerItemId == ITEM_JOB_SEARCH_RESULTS || selectedDrawerItemId == ITEM_AUTO_APPLY_QUEUE) {
                    displayScreen(selectedBottomTab, ITEM_JOB_SEARCH, false);
                } else if (selectedDrawerItemId == ITEM_GENERATED_COVER_LETTER) {
                    displayScreen(selectedBottomTab, ITEM_COVER_LETTER, false);
                } else if (selectedDrawerItemId == ITEM_JOB_ANALYSIS_RESULTS) {
                    displayScreen(selectedBottomTab, ITEM_JOB_ANALYZER, false);
                } else if (selectedBottomTab != TAB_DASHBOARD || selectedDrawerItemId != NO_DRAWER_SELECTION) {
                    displayScreen(TAB_DASHBOARD, NO_DRAWER_SELECTION, true);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, drawerBackCallback);
    }

    @Nullable
    private DashboardFragment findDashboardFragment() {
        return (DashboardFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_DASHBOARD_FRAGMENT);
    }

    @Nullable
    private ProfileFragment findProfileFragment() {
        return (ProfileFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_PROFILE_FRAGMENT);
    }

    @Nullable
    private CoverLetterFragment findCoverLetterFragment() {
        return (CoverLetterFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_COVER_LETTER_FRAGMENT);
    }

    @Nullable
    private GeneratedCoverLetterFragment findGeneratedCoverLetterFragment() {
        return (GeneratedCoverLetterFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_GENERATED_COVER_LETTER_FRAGMENT);
    }

    @Nullable
    private JobAnalyzerFragment findJobAnalyzerFragment() {
        return (JobAnalyzerFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_JOB_ANALYZER_FRAGMENT);
    }

    @Nullable
    private JobAnalysisResultsFragment findJobAnalysisResultsFragment() {
        return (JobAnalysisResultsFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_JOB_ANALYSIS_RESULTS_FRAGMENT);
    }

    @Nullable
    private SettingsFragment findSettingsFragment() {
        return (SettingsFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_SETTINGS_FRAGMENT);
    }

    @Nullable
    private SubscriptionFragment findSubscriptionFragment() {
        return (SubscriptionFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_SUBSCRIPTION_FRAGMENT);
    }

    @Nullable
    private MessagesFragment findMessagesFragment() {
        return (MessagesFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_MESSAGES_FRAGMENT);
    }

    @Nullable
    private JobSearchFragment findJobSearchFragment() {
        return (JobSearchFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_JOB_SEARCH_FRAGMENT);
    }

    @Nullable
    private JobSearchResultsFragment findJobSearchResultsFragment() {
        return (JobSearchResultsFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_JOB_SEARCH_RESULTS_FRAGMENT);
    }

    @Nullable
    private AutoApplyQueueFragment findAutoApplyQueueFragment() {
        return (AutoApplyQueueFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_AUTO_APPLY_QUEUE_FRAGMENT);
    }

    @Nullable
    private ApplicationsFragment findApplicationsFragment() {
        return (ApplicationsFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_APPLICATIONS_FRAGMENT);
    }

    @Nullable
    private OfferCompareFragment findOfferCompareFragment() {
        return (OfferCompareFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_OFFER_COMPARE_FRAGMENT);
    }

    @Nullable
    private MyResumesFragment findMyResumesFragment() {
        return (MyResumesFragment) getSupportFragmentManager()
                .findFragmentByTag(TAG_MY_RESUMES_FRAGMENT);
    }

    @Override
    public void onDashboardPlaceholderAction(@NonNull String featureTitle) {
        showPlaceholderMessage(
                getString(R.string.msg_dashboard_destination_placeholder, featureTitle)
        );
    }

    @Override
    public void onUploadResumePlaceholderClicked() {
        displayScreen(selectedBottomTab, ITEM_MY_RESUMES, false);
    }

    @Override
    public void onViewResumeClicked() {
        displayScreen(selectedBottomTab, ITEM_MY_RESUMES, false);
    }

    @Override
    public void onAnalyseJobClicked() {
        displayScreen(selectedBottomTab, ITEM_JOB_ANALYZER, false);
    }

    @Override
    public void onTrackApplicationClicked() {
        displayScreen(selectedBottomTab, ITEM_APPLICATIONS, false);
    }

    @Override
    public void onChangePhotoPlaceholderClicked() {
        showPlaceholderMessage(getString(R.string.msg_profile_photo_placeholder));
    }

    @Override
    public void onEditProfilePlaceholderClicked() {
        showPlaceholderMessage(getString(R.string.msg_profile_edit_placeholder));
    }

    private void showPlaceholderMessage(@NonNull String message) {
        if (binding == null) {
            return;
        }
        if (activeSnackbar != null) {
            activeSnackbar.dismiss();
        }
        Snackbar snackbar = Snackbar.make(
                binding.dashboardMainContent,
                message,
                Snackbar.LENGTH_SHORT
        );
        snackbar.setAnchorView(binding.includeDashboardBottomNavigation.dashboardBottomNavContainer);
        snackbar.show();
        activeSnackbar = snackbar;
    }

    @NonNull
    private static List<DashboardDrawerItem> createMainDrawerItems() {
        return Arrays.asList(
                new DashboardDrawerItem(ITEM_MY_RESUMES, R.string.nav_drawer_my_resumes, R.drawable.ic_nav_resumes, BadgeType.NONE),
                new DashboardDrawerItem(ITEM_COVER_LETTER, R.string.nav_drawer_cover_letter, R.drawable.ic_nav_cover_letter, BadgeType.AI),
                new DashboardDrawerItem(ITEM_JOB_ANALYZER, R.string.nav_drawer_job_analyzer, R.drawable.ic_nav_job_analyzer, BadgeType.AI),
                new DashboardDrawerItem(ITEM_JOB_SEARCH, R.string.nav_drawer_job_search, R.drawable.ic_nav_job_search, BadgeType.NEW),
                new DashboardDrawerItem(ITEM_APPLICATIONS, R.string.nav_drawer_applications, R.drawable.ic_nav_applications, BadgeType.NONE),
                new DashboardDrawerItem(ITEM_OFFER_COMPARE, R.string.nav_drawer_offer_compare, R.drawable.ic_nav_offer_compare, BadgeType.NONE)
        );
    }

    @NonNull
    private static List<DashboardDrawerItem> createAccountDrawerItems() {
        return Arrays.asList(
                new DashboardDrawerItem(ITEM_SUBSCRIPTION, R.string.nav_drawer_subscription, R.drawable.ic_crown_outline, BadgeType.NONE),
                new DashboardDrawerItem(ITEM_SETTINGS, R.string.nav_drawer_settings, R.drawable.ic_settings_outline, BadgeType.NONE)
        );
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_DRAWER_ITEM_ID, selectedDrawerItemId);
        outState.putInt(KEY_SELECTED_BOTTOM_TAB, selectedBottomTab);
    }

    @Override
    protected void onDestroy() {
        if (activeBottomNavAnimator != null) {
            activeBottomNavAnimator.cancel();
            activeBottomNavAnimator = null;
        }
        if (activeBottomNavColorAnimator != null) {
            activeBottomNavColorAnimator.cancel();
            activeBottomNavColorAnimator = null;
        }
        if (activeSnackbar != null) {
            activeSnackbar.dismiss();
            activeSnackbar = null;
        }
        drawerRowHolders.clear();
        binding = null;
        super.onDestroy();
    }

    private static final class DrawerRowHolder {
        final int itemId;
        final ItemDashboardDrawerMenuBinding binding;

        DrawerRowHolder(int itemId, @NonNull ItemDashboardDrawerMenuBinding binding) {
            this.itemId = itemId;
            this.binding = binding;
        }
    }
}
