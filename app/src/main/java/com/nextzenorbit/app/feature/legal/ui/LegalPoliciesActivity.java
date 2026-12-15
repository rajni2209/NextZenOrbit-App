package com.nextzenorbit.app.feature.legal.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Interpolator;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.ThemeManager;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ActivityLegalPoliciesBinding;
import com.nextzenorbit.app.databinding.LayoutLegalOverviewBinding;
import com.nextzenorbit.app.feature.legal.model.LegalConfig;
import com.nextzenorbit.app.feature.legal.model.LegalPolicyDocuments;
import com.nextzenorbit.app.feature.legal.model.PolicyDocument;
import com.nextzenorbit.app.feature.legal.model.PolicyItem;
import com.nextzenorbit.app.feature.legal.model.PolicyType;
import com.nextzenorbit.app.feature.walkthrough.ui.GradientTextHelper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Full-screen Legal & Policies experience hosting the stationary NextZen Orbit header, the
 * policy listing screen, and smooth horizontal transitions into reusable {@link PolicyDetailScreen}
 * documents with preserved navigation history and scroll position.
 */
public class LegalPoliciesActivity extends AppCompatActivity {

    public static final String EXTRA_INITIAL_POLICY = "extra_initial_policy";

    private static final String KEY_SELECTED_POLICY = "selected_policy";
    private static final String KEY_CURRENT_SCROLL_Y = "current_scroll_y";
    private static final String KEY_HISTORY_TYPES = "history_types";
    private static final String KEY_HISTORY_SCROLLS = "history_scrolls";
    private static final String KEY_OPENED_DIRECT_POLICY = "opened_direct_policy";
    private static final long PAGE_TRANSITION_MS = 270L;

    /**
     * Opens Legal &amp; Policies overview screen displaying all policy cards.
     */
    public static void start(@NonNull Context context) {
        Intent intent = new Intent(context, LegalPoliciesActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (UiUtils.areAnimationsEnabled(context)) {
            Bundle options = ActivityOptions.makeCustomAnimation(
                    context,
                    R.anim.walkthrough_enter,
                    R.anim.walkthrough_hold
            ).toBundle();
            context.startActivity(intent, options);
        } else {
            context.startActivity(intent);
        }
    }

    /**
     * Opens Legal &amp; Policies directly to the specified policy document.
     */
    public static void startWithPolicy(
            @NonNull Context context,
            @NonNull PolicyType policyType
    ) {
        Intent intent = new Intent(context, LegalPoliciesActivity.class);
        intent.putExtra(EXTRA_INITIAL_POLICY, policyType.name());
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (UiUtils.areAnimationsEnabled(context)) {
            Bundle options = ActivityOptions.makeCustomAnimation(
                    context,
                    R.anim.walkthrough_enter,
                    R.anim.walkthrough_hold
            ).toBundle();
            context.startActivity(intent, options);
        } else {
            context.startActivity(intent);
        }
    }

    private static final class PolicyHistoryEntry {
        final PolicyType policyType;
        final int scrollY;

        PolicyHistoryEntry(@NonNull PolicyType policyType, int scrollY) {
            this.policyType = policyType;
            this.scrollY = scrollY;
        }
    }

    private final Interpolator transitionInterpolator = new FastOutSlowInInterpolator();
    private final Deque<PolicyHistoryEntry> detailBackStack = new ArrayDeque<>();

    private ActivityLegalPoliciesBinding binding;
    private LayoutLegalOverviewBinding overviewBinding;
    @Nullable
    private PolicyDetailScreen currentDetailScreen;
    @Nullable
    private View.OnLayoutChangeListener headingLayoutListener;
    @Nullable
    private AnimatorSet activeTransition;
    @Nullable
    private PolicyType activePolicyType;
    private boolean openedDirectPolicy = false;
    private int currentBottomInsetPx = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);

        binding = ActivityLegalPoliciesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiUtils.configureEdgeToEdge(this, binding.getRoot());

        setupOverviewView();
        applyWindowInsets();
        setupBackNavigation();
        restoreStateIfNeeded(savedInstanceState);
    }

    private void setupOverviewView() {
        overviewBinding = LayoutLegalOverviewBinding.inflate(
                getLayoutInflater(),
                binding.legalContentViewport,
                false
        );
        headingLayoutListener = GradientTextHelper.applyHighlightGradient(
                overviewBinding.tvLegalHeading,
                R.string.legal_heading,
                R.string.legal_heading_highlight
        );

        populatePolicyCards();
        binding.legalContentViewport.addView(overviewBinding.getRoot());
    }

    private void populatePolicyCards() {
        List<PolicyItem> policies = LegalConfig.getPolicies();
        int cardGap = getResources().getDimensionPixelSize(R.dimen.legal_card_gap);
        LinearLayout container = overviewBinding.llLegalPolicyCards;
        container.removeAllViews();

        for (int i = 0; i < policies.size(); i++) {
            PolicyItem item = policies.get(i);
            PolicyCardView cardView = new PolicyCardView(this);
            cardView.bind(item, () -> openPolicyFromOverview(item.getType()));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            if (i > 0) {
                params.topMargin = cardGap;
            }
            cardView.setLayoutParams(params);
            container.addView(cardView);
        }
    }

    private void applyWindowInsets() {
        final View headerView = binding.includeLegalHeader.legalHeaderContainer;
        final int headerStart = headerView.getPaddingStart();
        final int headerTop = headerView.getPaddingTop();
        final int headerEnd = headerView.getPaddingEnd();
        final int headerBottom = headerView.getPaddingBottom();

        final View overviewScroll = overviewBinding.nsvLegalOverview;
        final int overviewBottom = overviewScroll.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.legalRoot, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            headerView.setPaddingRelative(
                    headerStart + insets.left,
                    headerTop + insets.top,
                    headerEnd + insets.right,
                    headerBottom
            );

            binding.legalContentViewport.setPaddingRelative(
                    insets.left,
                    0,
                    insets.right,
                    0
            );

            currentBottomInsetPx = insets.bottom;
            overviewScroll.setPaddingRelative(
                    overviewScroll.getPaddingStart(),
                    overviewScroll.getPaddingTop(),
                    overviewScroll.getPaddingEnd(),
                    overviewBottom + insets.bottom
            );
            if (currentDetailScreen != null) {
                currentDetailScreen.applyBottomInset(currentBottomInsetPx);
            }

            return windowInsets;
        });
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (activeTransition != null) {
                    return;
                }
                if (!detailBackStack.isEmpty()) {
                    popDetailHistoryEntry();
                } else if (activePolicyType != null && !openedDirectPolicy) {
                    navigateBackToOverview();
                } else {
                    closeToHome();
                }
            }
        });
    }

    private void restoreStateIfNeeded(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            String initialPolicyName = getIntent().getStringExtra(EXTRA_INITIAL_POLICY);
            if (initialPolicyName != null) {
                try {
                    PolicyType initialType = PolicyType.valueOf(initialPolicyName);
                    openedDirectPolicy = true;
                    showPolicyDetailImmediate(initialType, 0);
                } catch (IllegalArgumentException ignored) {
                    openedDirectPolicy = false;
                }
            }
            return;
        }
        openedDirectPolicy = savedInstanceState.getBoolean(KEY_OPENED_DIRECT_POLICY, false);
        ArrayList<String> historyNames = savedInstanceState.getStringArrayList(KEY_HISTORY_TYPES);
        int[] historyScrolls = savedInstanceState.getIntArray(KEY_HISTORY_SCROLLS);
        if (historyNames != null && historyScrolls != null
                && historyNames.size() == historyScrolls.length) {
            for (int i = historyNames.size() - 1; i >= 0; i--) {
                try {
                    detailBackStack.push(new PolicyHistoryEntry(
                            PolicyType.valueOf(historyNames.get(i)),
                            historyScrolls[i]
                    ));
                } catch (IllegalArgumentException ignored) {
                    // Ignore unknown saved entries
                }
            }
        }

        String savedPolicyName = savedInstanceState.getString(KEY_SELECTED_POLICY);
        int savedScrollY = savedInstanceState.getInt(KEY_CURRENT_SCROLL_Y, 0);
        if (savedPolicyName != null) {
            try {
                PolicyType savedType = PolicyType.valueOf(savedPolicyName);
                showPolicyDetailImmediate(savedType, savedScrollY);
            } catch (IllegalArgumentException ignored) {
                activePolicyType = null;
                detailBackStack.clear();
            }
        }
    }

    @NonNull
    private PolicyDetailScreen createDetailScreen(@NonNull PolicyType policyType, int targetScrollY) {
        PolicyDetailScreen detail = new PolicyDetailScreen(this);
        PolicyDocument document = LegalPolicyDocuments.getDocument(policyType);
        detail.bindDocument(document, this::openInlinePolicy);
        detail.applyBottomInset(currentBottomInsetPx);
        detail.setOnBackClicked(this::navigateBackToOverview);
        if (targetScrollY > 0) {
            detail.restoreScrollY(targetScrollY);
        }
        return detail;
    }

    private void openPolicyFromOverview(@NonNull PolicyType policyType) {
        if (activeTransition != null || activePolicyType == policyType) {
            return;
        }
        detailBackStack.clear();
        activePolicyType = policyType;

        PolicyDetailScreen incomingDetail = createDetailScreen(policyType, 0);
        currentDetailScreen = incomingDetail;

        View overviewView = overviewBinding.getRoot();
        transitionForward(overviewView, incomingDetail);
    }

    private void openInlinePolicy(@NonNull PolicyType targetType) {
        if (activeTransition != null || activePolicyType == targetType || activePolicyType == null) {
            return;
        }
        PolicyDetailScreen outgoingDetail = currentDetailScreen;
        int currentScrollY = outgoingDetail != null ? outgoingDetail.getContentScrollY() : 0;
        detailBackStack.push(new PolicyHistoryEntry(activePolicyType, currentScrollY));

        activePolicyType = targetType;
        PolicyDetailScreen incomingDetail = createDetailScreen(targetType, 0);
        currentDetailScreen = incomingDetail;

        View outgoingView = outgoingDetail != null ? outgoingDetail : overviewBinding.getRoot();
        transitionForward(outgoingView, incomingDetail);
    }

    private void popDetailHistoryEntry() {
        PolicyHistoryEntry previous = detailBackStack.pop();
        PolicyDetailScreen outgoingDetail = currentDetailScreen;
        activePolicyType = previous.policyType;

        PolicyDetailScreen incomingDetail = createDetailScreen(previous.policyType, previous.scrollY);
        currentDetailScreen = incomingDetail;

        if (outgoingDetail != null) {
            transitionBackward(outgoingDetail, incomingDetail);
        } else {
            showPolicyDetailImmediate(previous.policyType, previous.scrollY);
        }
    }

    private void navigateBackToOverview() {
        if (activeTransition != null || activePolicyType == null) {
            return;
        }
        openedDirectPolicy = false;
        detailBackStack.clear();
        activePolicyType = null;

        PolicyDetailScreen outgoingDetail = currentDetailScreen;
        currentDetailScreen = null;
        View overviewView = overviewBinding.getRoot();

        if (outgoingDetail != null) {
            transitionBackward(outgoingDetail, overviewView);
        } else {
            showOverviewImmediate();
        }
    }

    private void transitionForward(
            @NonNull View outgoingView,
            @NonNull PolicyDetailScreen incomingDetail
    ) {
        int width = binding.legalContentViewport.getWidth();
        boolean animate = UiUtils.areAnimationsEnabled(this) && width > 0;
        if (!animate) {
            incomingDetail.setTranslationX(0f);
            incomingDetail.setAlpha(1f);
            if (incomingDetail.getParent() == null) {
                binding.legalContentViewport.addView(incomingDetail);
            }
            binding.legalContentViewport.removeView(outgoingView);
            incomingDetail.playHeaderEntrance(false);
            return;
        }

        cancelActiveTransition();
        incomingDetail.setTranslationX(width);
        incomingDetail.setAlpha(0f);
        if (incomingDetail.getParent() == null) {
            binding.legalContentViewport.addView(incomingDetail);
        }

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(outgoingView, View.TRANSLATION_X, 0f, -width),
                ObjectAnimator.ofFloat(outgoingView, View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(incomingDetail, View.TRANSLATION_X, width, 0f),
                ObjectAnimator.ofFloat(incomingDetail, View.ALPHA, 0f, 1f)
        );
        set.setDuration(PAGE_TRANSITION_MS);
        set.setInterpolator(transitionInterpolator);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                activeTransition = null;
                binding.legalContentViewport.removeView(outgoingView);
                incomingDetail.setTranslationX(0f);
                incomingDetail.setAlpha(1f);
                incomingDetail.playHeaderEntrance(true);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                activeTransition = null;
                binding.legalContentViewport.removeView(outgoingView);
                incomingDetail.setTranslationX(0f);
                incomingDetail.setAlpha(1f);
                incomingDetail.playHeaderEntrance(false);
            }
        });
        activeTransition = set;
        set.start();
    }

    private void transitionBackward(@NonNull View outgoingView, @NonNull View incomingView) {
        int width = binding.legalContentViewport.getWidth();
        if (!UiUtils.areAnimationsEnabled(this) || width <= 0) {
            incomingView.setTranslationX(0f);
            incomingView.setAlpha(1f);
            if (incomingView.getParent() == null) {
                binding.legalContentViewport.addView(incomingView);
            }
            binding.legalContentViewport.removeView(outgoingView);
            return;
        }

        cancelActiveTransition();
        incomingView.setTranslationX(-width);
        incomingView.setAlpha(0f);
        if (incomingView.getParent() == null) {
            binding.legalContentViewport.addView(incomingView);
        }

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(outgoingView, View.TRANSLATION_X, 0f, width),
                ObjectAnimator.ofFloat(outgoingView, View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(incomingView, View.TRANSLATION_X, -width, 0f),
                ObjectAnimator.ofFloat(incomingView, View.ALPHA, 0f, 1f)
        );
        set.setDuration(PAGE_TRANSITION_MS);
        set.setInterpolator(transitionInterpolator);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                activeTransition = null;
                binding.legalContentViewport.removeView(outgoingView);
                incomingView.setTranslationX(0f);
                incomingView.setAlpha(1f);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                activeTransition = null;
                binding.legalContentViewport.removeView(outgoingView);
                incomingView.setTranslationX(0f);
                incomingView.setAlpha(1f);
            }
        });
        activeTransition = set;
        set.start();
    }

    private void showPolicyDetailImmediate(@NonNull PolicyType policyType, int targetScrollY) {
        activePolicyType = policyType;
        PolicyDetailScreen detail = createDetailScreen(policyType, targetScrollY);
        currentDetailScreen = detail;
        detail.setTranslationX(0f);
        detail.setAlpha(1f);
        detail.playHeaderEntrance(false);
        binding.legalContentViewport.removeAllViews();
        binding.legalContentViewport.addView(detail);
    }

    private void showOverviewImmediate() {
        activePolicyType = null;
        currentDetailScreen = null;
        View overviewView = overviewBinding.getRoot();
        overviewView.setTranslationX(0f);
        overviewView.setAlpha(1f);
        binding.legalContentViewport.removeAllViews();
        binding.legalContentViewport.addView(overviewView);
    }

    private void cancelActiveTransition() {
        if (activeTransition != null) {
            AnimatorSet animatorToCancel = activeTransition;
            activeTransition = null;
            animatorToCancel.removeAllListeners();
            animatorToCancel.cancel();
        }
    }

    @SuppressWarnings("deprecation")
    private void closeToHome() {
        finish();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                    OVERRIDE_TRANSITION_CLOSE,
                    R.anim.walkthrough_hold,
                    R.anim.walkthrough_exit
            );
        } else {
            overridePendingTransition(R.anim.walkthrough_hold, R.anim.walkthrough_exit);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_OPENED_DIRECT_POLICY, openedDirectPolicy);
        if (activePolicyType != null) {
            outState.putString(KEY_SELECTED_POLICY, activePolicyType.name());
        }
        if (currentDetailScreen != null) {
            outState.putInt(KEY_CURRENT_SCROLL_Y, currentDetailScreen.getContentScrollY());
        }
        if (!detailBackStack.isEmpty()) {
            ArrayList<String> names = new ArrayList<>(detailBackStack.size());
            int[] scrolls = new int[detailBackStack.size()];
            int idx = 0;
            for (PolicyHistoryEntry entry : detailBackStack) {
                names.add(entry.policyType.name());
                scrolls[idx++] = entry.scrollY;
            }
            outState.putStringArrayList(KEY_HISTORY_TYPES, names);
            outState.putIntArray(KEY_HISTORY_SCROLLS, scrolls);
        }
    }

    @Override
    protected void onDestroy() {
        cancelActiveTransition();
        if (overviewBinding != null && headingLayoutListener != null) {
            overviewBinding.tvLegalHeading.removeOnLayoutChangeListener(headingLayoutListener);
            headingLayoutListener = null;
        }
        binding = null;
        super.onDestroy();
    }
}
