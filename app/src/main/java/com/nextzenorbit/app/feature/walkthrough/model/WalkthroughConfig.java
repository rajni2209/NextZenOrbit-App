package com.nextzenorbit.app.feature.walkthrough.model;

import androidx.annotation.NonNull;

import com.nextzenorbit.app.R;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Centralized registry of walkthrough pages and page content items.
 * Pagination dots, footer controls, and screen navigation derive dynamically from this list.
 */
public final class WalkthroughConfig {

    public static final int AUTOMATION_COVERAGE_PERCENT = 91;

    private static final float[] MOMENTUM_CHART_POINTS = new float[]{
            0.18f, 0.68f, 0.34f, 0.60f, 0.90f
    };

    private static final List<WalkthroughPageConfig> PAGES = Collections.unmodifiableList(
            Arrays.asList(
                    new WalkthroughPageConfig("premium_features", WalkthroughPageType.PREMIUM_FEATURES),
                    new WalkthroughPageConfig("ai_platform", WalkthroughPageType.AI_PLATFORM),
                    new WalkthroughPageConfig("analytics", WalkthroughPageType.ANALYTICS),
                    new WalkthroughPageConfig("integrations", WalkthroughPageType.INTEGRATIONS)
            )
    );

    private static final List<FeatureCardItem> PREMIUM_FEATURES = Collections.unmodifiableList(
            Arrays.asList(
                    new FeatureCardItem(
                            R.drawable.ic_feature_resume,
                            R.string.walkthrough_feature_resume_title,
                            R.string.walkthrough_feature_resume_desc
                    ),
                    new FeatureCardItem(
                            R.drawable.ic_feature_analyzer,
                            R.string.walkthrough_feature_analyzer_title,
                            R.string.walkthrough_feature_analyzer_desc
                    ),
                    new FeatureCardItem(
                            R.drawable.ic_feature_tracker,
                            R.string.walkthrough_feature_tracker_title,
                            R.string.walkthrough_feature_tracker_desc
                    ),
                    new FeatureCardItem(
                            R.drawable.ic_feature_cover_letter,
                            R.string.walkthrough_feature_cover_letter_title,
                            R.string.walkthrough_feature_cover_letter_desc
                    ),
                    new FeatureCardItem(
                            R.drawable.ic_feature_radar,
                            R.string.walkthrough_feature_radar_title,
                            R.string.walkthrough_feature_radar_desc
                    ),
                    new FeatureCardItem(
                            R.drawable.ic_feature_intelligence,
                            R.string.walkthrough_feature_intelligence_title,
                            R.string.walkthrough_feature_intelligence_desc
                    )
            )
    );

    private static final List<JourneyStepItem> JOURNEY_STEPS = Collections.unmodifiableList(
            Arrays.asList(
                    new JourneyStepItem(
                            R.string.walkthrough_journey_step_01_num,
                            R.string.walkthrough_journey_step_01_title,
                            R.string.walkthrough_journey_step_01_desc
                    ),
                    new JourneyStepItem(
                            R.string.walkthrough_journey_step_02_num,
                            R.string.walkthrough_journey_step_02_title,
                            R.string.walkthrough_journey_step_02_desc
                    ),
                    new JourneyStepItem(
                            R.string.walkthrough_journey_step_03_num,
                            R.string.walkthrough_journey_step_03_title,
                            R.string.walkthrough_journey_step_03_desc
                    ),
                    new JourneyStepItem(
                            R.string.walkthrough_journey_step_04_num,
                            R.string.walkthrough_journey_step_04_title,
                            R.string.walkthrough_journey_step_04_desc
                    )
            )
    );

    private static final List<OrbitModuleItem> ORBIT_MODULES = Collections.unmodifiableList(
            Arrays.asList(
                    new OrbitModuleItem(
                            R.string.walkthrough_module_resume_title,
                            R.string.walkthrough_module_resume_desc
                    ),
                    new OrbitModuleItem(
                            R.string.walkthrough_module_analyzer_title,
                            R.string.walkthrough_module_analyzer_desc
                    ),
                    new OrbitModuleItem(
                            R.string.walkthrough_module_cover_title,
                            R.string.walkthrough_module_cover_desc
                    ),
                    new OrbitModuleItem(
                            R.string.walkthrough_module_tracker_title,
                            R.string.walkthrough_module_tracker_desc
                    )
            )
    );

    private static final List<CapabilityIndicatorItem> CAPABILITY_INDICATORS = Collections.unmodifiableList(
            Arrays.asList(
                    new CapabilityIndicatorItem(
                            R.color.brand_secondary,
                            R.string.walkthrough_capability_resume
                    ),
                    new CapabilityIndicatorItem(
                            R.color.brand_purple,
                            R.string.walkthrough_capability_analysis
                    ),
                    new CapabilityIndicatorItem(
                            R.color.brand_cyan,
                            R.string.walkthrough_capability_tracking
                    )
            )
    );

    private static final List<Integer> ANALYTICS_CAPABILITIES = Collections.unmodifiableList(
            Arrays.asList(
                    R.string.walkthrough_analytics_cap_1,
                    R.string.walkthrough_analytics_cap_2,
                    R.string.walkthrough_analytics_cap_3
            )
    );

    private static final List<CapabilityIndicatorItem> INTEGRATION_CAPABILITIES = Collections.unmodifiableList(
            Arrays.asList(
                    new CapabilityIndicatorItem(
                            R.color.brand_secondary,
                            R.string.walkthrough_integrations_cap_1
                    ),
                    new CapabilityIndicatorItem(
                            R.color.brand_purple,
                            R.string.walkthrough_integrations_cap_2
                    ),
                    new CapabilityIndicatorItem(
                            R.color.brand_cyan,
                            R.string.walkthrough_integrations_cap_3
                    )
            )
    );

    private static final List<FeatureCardItem> INTEGRATION_CARDS = Collections.unmodifiableList(
            Arrays.asList(
                    new FeatureCardItem(
                            R.drawable.ic_feature_resume,
                            R.string.walkthrough_integration_ats_title,
                            R.string.walkthrough_integration_ats_desc
                    ),
                    new FeatureCardItem(
                            R.drawable.ic_integration_globe,
                            R.string.walkthrough_integration_boards_title,
                            R.string.walkthrough_integration_boards_desc
                    ),
                    new FeatureCardItem(
                            R.drawable.ic_integration_workflow,
                            R.string.walkthrough_integration_workflows_title,
                            R.string.walkthrough_integration_workflows_desc
                    ),
                    new FeatureCardItem(
                            R.drawable.logo_nextzen_orbit_icon,
                            R.string.walkthrough_integration_nextzen_title,
                            R.string.walkthrough_integration_nextzen_desc
                    )
            )
    );

    private static final List<AnalyticsMetricItem> ANALYTICS_METRICS = Collections.unmodifiableList(
            Arrays.asList(
                    new AnalyticsMetricItem(
                            R.string.walkthrough_metric_interview_rate_label,
                            "+",
                            41f,
                            0,
                            "%"
                    ),
                    new AnalyticsMetricItem(
                            R.string.walkthrough_metric_response_time_label,
                            "",
                            3.2f,
                            1,
                            "d"
                    ),
                    new AnalyticsMetricItem(
                            R.string.walkthrough_metric_active_roles_label,
                            "",
                            18f,
                            0,
                            ""
                    )
            )
    );

    private WalkthroughConfig() {
        // Utility holder
    }

    @NonNull
    public static List<WalkthroughPageConfig> getPages() {
        return PAGES;
    }

    @NonNull
    public static List<FeatureCardItem> getPremiumFeatures() {
        return PREMIUM_FEATURES;
    }

    @NonNull
    public static List<JourneyStepItem> getJourneySteps() {
        return JOURNEY_STEPS;
    }

    @NonNull
    public static List<OrbitModuleItem> getOrbitModules() {
        return ORBIT_MODULES;
    }

    @NonNull
    public static List<CapabilityIndicatorItem> getCapabilityIndicators() {
        return CAPABILITY_INDICATORS;
    }

    @NonNull
    public static List<Integer> getAnalyticsCapabilities() {
        return ANALYTICS_CAPABILITIES;
    }

    @NonNull
    public static List<AnalyticsMetricItem> getAnalyticsMetrics() {
        return ANALYTICS_METRICS;
    }

    @NonNull
    public static List<CapabilityIndicatorItem> getIntegrationCapabilities() {
        return INTEGRATION_CAPABILITIES;
    }

    @NonNull
    public static List<FeatureCardItem> getIntegrationCards() {
        return INTEGRATION_CARDS;
    }

    @NonNull
    public static float[] getMomentumChartPoints() {
        return MOMENTUM_CHART_POINTS.clone();
    }
}
