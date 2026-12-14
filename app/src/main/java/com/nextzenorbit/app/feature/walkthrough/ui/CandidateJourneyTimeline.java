package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.feature.walkthrough.model.JourneyStepItem;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Vertical step-by-step admission timeline explaining the 4-stage Orbit candidate flow.
 */
public class CandidateJourneyTimeline extends LinearLayout {

    private static final long STEP_STAGGER_MS = 60L;

    private final List<JourneyStep> stepViews = new ArrayList<>();

    public CandidateJourneyTimeline(@NonNull Context context) {
        this(context, null);
    }

    public CandidateJourneyTimeline(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CandidateJourneyTimeline(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        setOrientation(VERTICAL);
        buildSteps();
    }

    private void buildSteps() {
        removeAllViews();
        stepViews.clear();

        List<JourneyStepItem> items = WalkthroughConfig.getJourneySteps();
        for (int i = 0; i < items.size(); i++) {
            JourneyStep stepView = new JourneyStep(getContext());
            stepView.bind(items.get(i), i == items.size() - 1);
            stepView.setLayoutParams(new LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.WRAP_CONTENT
            ));
            stepViews.add(stepView);
            addView(stepView);
        }
    }

    /**
     * Prepares all steps in their hidden initial state prior to entrance reveal.
     */
    public void prepareForEntrance() {
        for (JourneyStep step : stepViews) {
            step.prepareForEntrance();
        }
    }

    /**
     * Sequentially reveals steps 01 through 04 with subtle upward slide and connector growth.
     */
    public void playEntranceAnimation(boolean animate) {
        for (int i = 0; i < stepViews.size(); i++) {
            stepViews.get(i).animateEntrance(i * STEP_STAGGER_MS, animate);
        }
    }
}
