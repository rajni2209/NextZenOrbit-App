package com.nextzenorbit.app.feature.dashboard.model;

import java.util.Arrays;
import java.util.List;

/**
 * Centralized temporary demonstration data for the Subscription screen.
 * Replace with backend models during future API integration.
 */
public final class SubscriptionDemoData {

    public static final String CURRENT_PLAN_NAME = "Gold";
    public static final String CURRENT_PLAN_PRICE_FMT = "$199/month";
    public static final String CURRENT_PLAN_STATUS = "Active";
    public static final String CURRENT_PERIOD_ENDS = "12 Oct 2027";

    public static final String USAGE_AI_TOKENS = "0 / Unlimited";
    public static final String USAGE_RESUMES = "4 / Unlimited";

    public static final String PRICE_SILVER = "₹13,999/month";
    public static final String PRICE_GOLD = "₹18,999/month";
    public static final String PRICE_ELITE = "₹23,999/month";

    public static final List<String> SILVER_FEATURES = Arrays.asList(
            "Unlimited Resumes",
            "300 Applications/month",
            "Assigned recruiter support",
            "Advanced resume parsing",
            "Cover letter generator",
            "Priority AI processing"
    );

    public static final List<String> GOLD_FEATURES = Arrays.asList(
            "Unlimited Resumes",
            "400 Applications/month",
            "Assigned recruiter support",
            "Advanced resume parsing",
            "Cover letter generator",
            "Priority AI processing"
    );

    public static final List<String> ELITE_FEATURES = Arrays.asList(
            "Unlimited Resumes",
            "500 Applications/month",
            "Assigned recruiter support",
            "Advanced resume parsing",
            "Cover letter generator",
            "Priority AI processing"
    );

    public static final String TERMS_URL = "https://app.nextzenorbit.com/terms";
    public static final String REFUND_URL = "https://app.nextzenorbit.com/refund";

    private SubscriptionDemoData() {
        // Data holder
    }
}
