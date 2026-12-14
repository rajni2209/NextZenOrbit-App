package com.nextzenorbit.app.feature.walkthrough.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

import java.util.List;

public class WalkthroughConfigTest {

    @Test
    public void getPages_containsAllFourWalkthroughScreensInOrder() {
        List<WalkthroughPageConfig> pages = WalkthroughConfig.getPages();
        assertEquals(4, pages.size());
        assertEquals(WalkthroughPageType.PREMIUM_FEATURES, pages.get(0).getType());
        assertEquals(WalkthroughPageType.AI_PLATFORM, pages.get(1).getType());
        assertEquals(WalkthroughPageType.ANALYTICS, pages.get(2).getType());
        assertEquals(WalkthroughPageType.INTEGRATIONS, pages.get(3).getType());
    }

    @Test
    public void getPremiumFeatures_containsAllSixFeatureCardsWithValidResources() {
        List<FeatureCardItem> features = WalkthroughConfig.getPremiumFeatures();
        assertEquals(6, features.size());
        for (FeatureCardItem item : features) {
            assertNotEquals(0, item.getIconRes());
            assertNotEquals(0, item.getTitleRes());
            assertNotEquals(0, item.getDescriptionRes());
        }
    }

    @Test
    public void getAiPlatformAnalyticsAndIntegrationsContent_matchSpec() {
        assertEquals(4, WalkthroughConfig.getJourneySteps().size());
        assertEquals(4, WalkthroughConfig.getOrbitModules().size());
        assertEquals(3, WalkthroughConfig.getCapabilityIndicators().size());
        assertEquals(91, WalkthroughConfig.AUTOMATION_COVERAGE_PERCENT);
        assertEquals(3, WalkthroughConfig.getAnalyticsCapabilities().size());
        assertEquals(3, WalkthroughConfig.getAnalyticsMetrics().size());
        assertEquals(5, WalkthroughConfig.getMomentumChartPoints().length);
        assertEquals(3, WalkthroughConfig.getIntegrationCapabilities().size());
        List<FeatureCardItem> integrationCards = WalkthroughConfig.getIntegrationCards();
        assertEquals(4, integrationCards.size());
        for (FeatureCardItem item : integrationCards) {
            assertNotEquals(0, item.getIconRes());
            assertNotEquals(0, item.getTitleRes());
            assertNotEquals(0, item.getDescriptionRes());
        }
    }
}
