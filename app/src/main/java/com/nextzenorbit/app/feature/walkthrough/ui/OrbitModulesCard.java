package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.databinding.ComponentWalkthroughOrbitModulesCardBinding;
import com.nextzenorbit.app.feature.walkthrough.model.OrbitModuleItem;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughConfig;

import java.util.List;

/**
 * Compact dashboard card showcasing four featured Orbit modules and the 91% automation coverage
 * animated progress bar.
 */
public class OrbitModulesCard extends FrameLayout {

    private final ComponentWalkthroughOrbitModulesCardBinding binding;

    public OrbitModulesCard(@NonNull Context context) {
        this(context, null);
    }

    public OrbitModulesCard(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public OrbitModulesCard(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = ComponentWalkthroughOrbitModulesCardBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
        populateModuleRows();
        configureAutomationCoverage();
    }

    private void populateModuleRows() {
        List<OrbitModuleItem> modules = WalkthroughConfig.getOrbitModules();
        int rowGap = getResources().getDimensionPixelSize(R.dimen.walkthrough_module_row_gap);

        LinearLayout container = binding.llOrbitModuleRows;
        container.removeAllViews();

        for (int i = 0; i < modules.size(); i++) {
            OrbitModuleRow row = new OrbitModuleRow(getContext());
            row.bind(modules.get(i));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            if (i > 0) {
                params.topMargin = rowGap;
            }
            row.setLayoutParams(params);
            container.addView(row);
        }
    }

    private void configureAutomationCoverage() {
        binding.animatedCoverageProgress.setProgressUpdateListener(percent ->
                binding.tvAutomationCoverageValue.setText(
                        getContext().getString(R.string.walkthrough_automation_coverage_format, percent)
                )
        );
        binding.tvAutomationCoverageValue.setText(
                getContext().getString(R.string.walkthrough_automation_coverage_format, 0)
        );
    }

    /**
     * Resets the coverage meter to 0% before animating forward.
     */
    public void resetCoverageProgress() {
        binding.animatedCoverageProgress.resetToZero();
    }

    /**
     * Animates the automation coverage progress bar from 0% to the configured 91% value.
     */
    public void animateCoverageProgress(boolean animate) {
        binding.animatedCoverageProgress.animateToPercent(
                WalkthroughConfig.AUTOMATION_COVERAGE_PERCENT,
                animate
        );
    }

    @Override
    protected void onDetachedFromWindow() {
        binding.animatedCoverageProgress.setProgressUpdateListener(null);
        super.onDetachedFromWindow();
    }
}
