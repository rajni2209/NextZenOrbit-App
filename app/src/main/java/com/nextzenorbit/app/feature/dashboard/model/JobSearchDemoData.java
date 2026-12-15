package com.nextzenorbit.app.feature.dashboard.model;

import java.util.Arrays;
import java.util.List;

/**
 * Centralized temporary demonstration data for the Job Search screen.
 * Replace with backend models during future API integration.
 */
public final class JobSearchDemoData {

    public static final List<String> COUNTRIES = Arrays.asList(
            "United States",
            "India",
            "United Kingdom",
            "Canada",
            "Australia",
            "New Zealand",
            "South Africa",
            "Singapore"
    );

    public static final String DEFAULT_COUNTRY = "India";

    public static final List<String> SORT_OPTIONS = Arrays.asList(
            "Provider relevance",
            "Newest first",
            "Salary"
    );

    public static final String DEFAULT_SORT = "Provider relevance";

    public static final List<String> POSTED_WITHIN_OPTIONS = Arrays.asList(
            "Any time",
            "1 day",
            "3 days",
            "7 days",
            "14 days",
            "30 days"
    );

    public static final String DEFAULT_POSTED_WITHIN = "Any time";

    public static final List<String> EMPLOYMENT_TYPE_OPTIONS = Arrays.asList(
            "Any",
            "Permanent",
            "Contract",
            "Full time only"
    );

    public static final String DEFAULT_EMPLOYMENT_TYPE = "Any";

    private JobSearchDemoData() {
        // Data holder
    }
}
