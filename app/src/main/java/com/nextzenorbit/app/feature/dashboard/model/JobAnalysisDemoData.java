package com.nextzenorbit.app.feature.dashboard.model;

import java.util.Arrays;
import java.util.List;

/**
 * Centralized temporary demonstration data for the Job Analysis Results screen.
 * Replace with backend response models during future business logic integration.
 */
public final class JobAnalysisDemoData {

    public static final int OVERALL_MATCH_SCORE = 72;
    public static final String MATCH_SCORE_DESCRIPTION =
            "Good match with room for improvement. Consider enhancing the gaps below.";

    public static final int TECHNICAL_SCORE = 70;
    public static final int EXPERIENCE_SCORE = 80;
    public static final int EDUCATION_SCORE = 75;
    public static final int SOFT_SKILLS_SCORE = 65;

    public static final String RECOMMENDATIONS_SUBTITLE =
            "Focus on strengthening a few key areas to improve your overall match with the role.";

    public static final List<String> RECOMMENDATIONS = Arrays.asList(
            "Highlight relevant projects that match the job requirements.",
            "Include relevant skills mentioned in the job description that you genuinely possess.",
            "Add measurable achievements where supported by your experience."
    );

    public static final List<String> MATCHED_SKILLS = Arrays.asList(
            "Java", "Android", "Kotlin", "XML", "REST APIs", "Git", "SQLite"
    );

    public static final List<String> MISSING_SKILLS = Arrays.asList(
            "Spring Boot", "Docker", "Kubernetes", "AWS", "CI/CD"
    );

    public static final int DEFAULT_SELECTED_OPTIMIZATION_OPTION = 1; // 0: Keep It Factual, 1: Enhance Strategically, 2: Modernize Match

    public static final int REMAINING_ACTIONS = 50;
    public static final int TOTAL_DAILY_ACTIONS = 50;
    public static final String RESET_TIME = "00:00 GMT";

    private JobAnalysisDemoData() {
        // Data holder
    }
}
