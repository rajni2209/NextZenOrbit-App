package com.nextzenorbit.app.feature.dashboard.ui;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentSubscriptionBinding;
import com.nextzenorbit.app.feature.dashboard.model.SubscriptionDemoData;

import java.util.List;

/**
 * Subscription screen displaying current plan, resource usage, accordion-style expandable
 * plans (Silver, Gold, Elite), terms agreement with external links, payment method selection,
 * and a conditional payment action button.
 */
public class SubscriptionFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;
    private static final int PLAN_SILVER = 0;
    private static final int PLAN_GOLD = 1;
    private static final int PLAN_ELITE = 2;

    @Nullable
    private FragmentSubscriptionBinding binding;

    private int expandedPlanIndex = -1; // Initially all collapsed
    private int selectedPaymentMethod = 0; // 0: Card, 1: UPI, 2: NetBanking

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentSubscriptionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupPaymentStatus();
        setupCurrentPlan();
        setupUsage();
        setupPlansAccordion();
        setupPaymentOptions();
    }

    /**
     * Smoothly scrolls the subscription content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvSubscriptionContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llSubscriptionIntro;
        final View contentView = binding.llSubscriptionScrollContent;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llSubscriptionRoot, (v, windowInsets) -> {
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

        binding.llSubscriptionRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llSubscriptionRoot);
            }
        });
    }

    private void setupPaymentStatus() {
        if (binding == null) {
            return;
        }
        View btnCheck = binding.includeSubscriptionPaymentStatus.btnCheckPaymentStatus;
        UiUtils.attachPressScaleFeedback(btnCheck, PRESS_SCALE);
        btnCheck.setOnClickListener(v -> {
            // Temporary UI click feedback
        });
    }

    private void setupCurrentPlan() {
        if (binding == null) {
            return;
        }
        binding.includeSubscriptionCurrentPlan.tvCurrentPlanName.setText(SubscriptionDemoData.CURRENT_PLAN_NAME);
        binding.includeSubscriptionCurrentPlan.tvCurrentPlanPrice.setText(SubscriptionDemoData.CURRENT_PLAN_PRICE_FMT);
        binding.includeSubscriptionCurrentPlan.tvCurrentPeriodEndsValue.setText(SubscriptionDemoData.CURRENT_PERIOD_ENDS);
    }

    private void setupUsage() {
        if (binding == null) {
            return;
        }
        binding.includeSubscriptionUsage.tvUsageAiTokensValue.setText(SubscriptionDemoData.USAGE_AI_TOKENS);
        binding.includeSubscriptionUsage.tvUsageResumesValue.setText(SubscriptionDemoData.USAGE_RESUMES);
    }

    private void setupPlansAccordion() {
        if (binding == null) {
            return;
        }
        // Bind plan headers
        View silverHeader = binding.includeSubscriptionPlans.planSilverHeader;
        View goldHeader = binding.includeSubscriptionPlans.planGoldHeader;
        View eliteHeader = binding.includeSubscriptionPlans.planEliteHeader;

        UiUtils.attachPressScaleFeedback(silverHeader, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(goldHeader, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(eliteHeader, PRESS_SCALE);

        silverHeader.setOnClickListener(v -> togglePlan(PLAN_SILVER));
        goldHeader.setOnClickListener(v -> togglePlan(PLAN_GOLD));
        eliteHeader.setOnClickListener(v -> togglePlan(PLAN_ELITE));

        // Populate feature lists
        populateFeaturesList(
                binding.includeSubscriptionPlans.llSilverFeaturesList,
                SubscriptionDemoData.SILVER_FEATURES
        );
        populateFeaturesList(
                binding.includeSubscriptionPlans.llGoldFeaturesList,
                SubscriptionDemoData.GOLD_FEATURES
        );
        populateFeaturesList(
                binding.includeSubscriptionPlans.llEliteFeaturesList,
                SubscriptionDemoData.ELITE_FEATURES
        );
    }

    private void populateFeaturesList(@NonNull LinearLayout parent, @NonNull List<String> features) {
        parent.removeAllViews();
        int marginPx = UiUtils.dpToPxInt(requireContext(), 8);

        for (String feature : features) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(0, marginPx / 2, 0, marginPx / 2);

            ImageView checkIcon = new ImageView(requireContext());
            int iconSize = UiUtils.dpToPxInt(requireContext(), 16);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(iconSize, iconSize);
            iconParams.rightMargin = UiUtils.dpToPxInt(requireContext(), 10);
            checkIcon.setLayoutParams(iconParams);
            checkIcon.setImageResource(R.drawable.ic_check);
            checkIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.brand_secondary));

            TextView tvText = new TextView(requireContext());
            tvText.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            tvText.setText(feature);
            tvText.setTextColor(ContextCompat.getColor(requireContext(), R.color.home_text_primary));
            tvText.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14f);

            row.addView(checkIcon);
            row.addView(tvText);
            parent.addView(row);
        }
    }

    private void togglePlan(int targetPlan) {
        if (binding == null) {
            return;
        }

        if (expandedPlanIndex == targetPlan) {
            expandedPlanIndex = -1; // Collapse
        } else {
            expandedPlanIndex = targetPlan;
        }

        updatePlanExpansionState(PLAN_SILVER, binding.includeSubscriptionPlans.llSilverExpandableContent, binding.includeSubscriptionPlans.ivSilverChevron);
        updatePlanExpansionState(PLAN_GOLD, binding.includeSubscriptionPlans.llGoldExpandableContent, binding.includeSubscriptionPlans.ivGoldChevron);
        updatePlanExpansionState(PLAN_ELITE, binding.includeSubscriptionPlans.llEliteExpandableContent, binding.includeSubscriptionPlans.ivEliteChevron);

        updatePaymentSectionVisibility();
    }

    private void updatePlanExpansionState(int planIndex, @NonNull View contentContainer, @NonNull ImageView chevron) {
        boolean isExpanded = (expandedPlanIndex == planIndex);
        contentContainer.setVisibility(isExpanded ? View.VISIBLE : View.GONE);

        float targetRotation = isExpanded ? 180f : 0f;
        if (UiUtils.areAnimationsEnabled(requireContext())) {
            ObjectAnimator.ofFloat(chevron, View.ROTATION, chevron.getRotation(), targetRotation)
                    .setDuration(200L)
                    .start();
        } else {
            chevron.setRotation(targetRotation);
        }
    }

    private void updatePaymentSectionVisibility() {
        if (binding == null) {
            return;
        }

        View paymentSection = binding.includeSubscriptionPaymentOptions.llSubscriptionPaymentSection;

        if (expandedPlanIndex == PLAN_SILVER) {
            paymentSection.setVisibility(View.VISIBLE);
            binding.includeSubscriptionPaymentOptions.tvBtnPayText.setText(
                    getString(R.string.subscription_btn_pay_fmt, SubscriptionDemoData.PRICE_SILVER)
            );
            resetPaymentControls();
        } else if (expandedPlanIndex == PLAN_ELITE) {
            paymentSection.setVisibility(View.VISIBLE);
            binding.includeSubscriptionPaymentOptions.tvBtnPayText.setText(
                    getString(R.string.subscription_btn_pay_fmt, SubscriptionDemoData.PRICE_ELITE)
            );
            resetPaymentControls();
        } else {
            paymentSection.setVisibility(View.GONE);
        }
    }

    private void resetPaymentControls() {
        if (binding == null) {
            return;
        }
        binding.includeSubscriptionPaymentOptions.cbTermsAgree.setChecked(false);
        selectPaymentMethod(0); // Card selected by default
    }

    private void setupPaymentOptions() {
        if (binding == null) {
            return;
        }

        setupTermsTextWithLinks();

        binding.includeSubscriptionPaymentOptions.cbTermsAgree.setOnCheckedChangeListener(
                (buttonView, isChecked) -> updatePayButtonState()
        );

        View optCard = binding.includeSubscriptionPaymentOptions.optPayCard;
        View optUpi = binding.includeSubscriptionPaymentOptions.optPayUpi;
        View optNetBanking = binding.includeSubscriptionPaymentOptions.optPayNetbanking;

        optCard.setOnClickListener(v -> selectPaymentMethod(0));
        optUpi.setOnClickListener(v -> selectPaymentMethod(1));
        optNetBanking.setOnClickListener(v -> selectPaymentMethod(2));

        View btnPay = binding.includeSubscriptionPaymentOptions.btnPayInr;
        UiUtils.attachPressScaleFeedback(btnPay, PRESS_SCALE);
        btnPay.setOnClickListener(v -> {
            // Temporary UI click feedback
        });
    }

    private void selectPaymentMethod(int index) {
        if (binding == null) {
            return;
        }
        this.selectedPaymentMethod = index;

        binding.includeSubscriptionPaymentOptions.rbPayCard.setChecked(index == 0);
        binding.includeSubscriptionPaymentOptions.rbPayUpi.setChecked(index == 1);
        binding.includeSubscriptionPaymentOptions.rbPayNetbanking.setChecked(index == 2);

        updatePayButtonState();
    }

    private void updatePayButtonState() {
        if (binding == null) {
            return;
        }

        boolean termsChecked = binding.includeSubscriptionPaymentOptions.cbTermsAgree.isChecked();
        boolean methodSelected = selectedPaymentMethod >= 0;
        boolean canPay = termsChecked && methodSelected;

        View btnPay = binding.includeSubscriptionPaymentOptions.btnPayInr;
        btnPay.setEnabled(canPay);
        btnPay.setClickable(canPay);
        btnPay.setFocusable(canPay);
        btnPay.setAlpha(canPay ? 1.0f : 0.5f);
    }

    private void setupTermsTextWithLinks() {
        if (binding == null) {
            return;
        }

        String fullText = getString(R.string.subscription_terms_text);
        SpannableString ss = new SpannableString(fullText);

        // Bold "No Job Guarantee"
        int startNoJob = fullText.indexOf("No Job Guarantee");
        if (startNoJob >= 0) {
            ss.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), startNoJob, startNoJob + "No Job Guarantee".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // Bold "No Refunds"
        int startNoRefunds = fullText.indexOf("No Refunds");
        if (startNoRefunds >= 0) {
            ss.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), startNoRefunds, startNoRefunds + "No Refunds".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // Link "Terms"
        int startTerms = fullText.indexOf("Terms");
        if (startTerms >= 0) {
            ss.setSpan(new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    openExternalUrl(SubscriptionDemoData.TERMS_URL);
                }

                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setColor(ContextCompat.getColor(requireContext(), R.color.brand_secondary));
                    ds.setUnderlineText(true);
                }
            }, startTerms, startTerms + "Terms".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        // Link "Refund Policy"
        int startRefund = fullText.indexOf("Refund Policy");
        if (startRefund >= 0) {
            ss.setSpan(new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    openExternalUrl(SubscriptionDemoData.REFUND_URL);
                }

                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setColor(ContextCompat.getColor(requireContext(), R.color.brand_secondary));
                    ds.setUnderlineText(true);
                }
            }, startRefund, startRefund + "Refund Policy".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        binding.includeSubscriptionPaymentOptions.tvTermsAgreementText.setText(ss);
        binding.includeSubscriptionPaymentOptions.tvTermsAgreementText.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void openExternalUrl(@NonNull String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception ignored) {
            // Safely ignore if no browser app available
        }
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
