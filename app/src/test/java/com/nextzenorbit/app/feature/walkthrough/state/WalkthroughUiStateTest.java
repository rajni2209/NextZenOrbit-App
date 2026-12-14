package com.nextzenorbit.app.feature.walkthrough.state;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughPageConfig;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughPageType;

import org.junit.Test;

import java.util.List;

public class WalkthroughUiStateTest {

    @Test
    public void footerNavigationFlags_matchWalkthroughPagePositions() {
        List<WalkthroughPageConfig> pages = WalkthroughConfig.getPages();
        assertEquals(4, pages.size());

        WalkthroughUiState first = new WalkthroughUiState(
                0,
                pages.size(),
                WalkthroughUiState.DIRECTION_NONE,
                pages.get(0)
        );
        assertFalse(first.canGoPrevious());
        assertTrue(first.canGoNext());

        WalkthroughUiState middle = new WalkthroughUiState(
                2,
                pages.size(),
                WalkthroughUiState.DIRECTION_NEXT,
                pages.get(2)
        );
        assertTrue(middle.canGoPrevious());
        assertTrue(middle.canGoNext());

        WalkthroughUiState integrations = new WalkthroughUiState(
                3,
                pages.size(),
                WalkthroughUiState.DIRECTION_NEXT,
                pages.get(3)
        );
        assertEquals(WalkthroughPageType.INTEGRATIONS, integrations.getCurrentPage().getType());
        assertTrue(integrations.canGoPrevious());
        assertFalse(integrations.canGoNext());
    }
}
