package com.nextzenorbit.app.feature.walkthrough.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughPageConfig;
import com.nextzenorbit.app.feature.walkthrough.state.WalkthroughUiState;

import java.util.List;

/**
 * Manages active walkthrough page index, bounds safety, and navigation transitions.
 */
public class WalkthroughViewModel extends ViewModel {

    private final List<WalkthroughPageConfig> pages = WalkthroughConfig.getPages();
    private final MutableLiveData<WalkthroughUiState> uiState = new MutableLiveData<>();
    private boolean transitionInProgress = false;

    public WalkthroughViewModel() {
        if (!pages.isEmpty()) {
            uiState.setValue(new WalkthroughUiState(
                    0,
                    pages.size(),
                    WalkthroughUiState.DIRECTION_NONE,
                    pages.get(0)
            ));
        }
    }

    @NonNull
    public LiveData<WalkthroughUiState> getUiState() {
        return uiState;
    }

    public void setTransitionInProgress(boolean inProgress) {
        this.transitionInProgress = inProgress;
    }

    /**
     * Advances to the next walkthrough page when one exists and no transition is active.
     */
    public void onNextClicked() {
        if (transitionInProgress) {
            return;
        }
        WalkthroughUiState current = uiState.getValue();
        if (current == null || !current.canGoNext()) {
            return;
        }
        int nextIndex = current.getCurrentIndex() + 1;
        uiState.setValue(new WalkthroughUiState(
                nextIndex,
                pages.size(),
                WalkthroughUiState.DIRECTION_NEXT,
                pages.get(nextIndex)
        ));
    }

    /**
     * Returns to the previous walkthrough page when available and no transition is active.
     */
    public void onPreviousClicked() {
        if (transitionInProgress) {
            return;
        }
        WalkthroughUiState current = uiState.getValue();
        if (current == null || !current.canGoPrevious()) {
            return;
        }
        int prevIndex = current.getCurrentIndex() - 1;
        uiState.setValue(new WalkthroughUiState(
                prevIndex,
                pages.size(),
                WalkthroughUiState.DIRECTION_PREVIOUS,
                pages.get(prevIndex)
        ));
    }
}
