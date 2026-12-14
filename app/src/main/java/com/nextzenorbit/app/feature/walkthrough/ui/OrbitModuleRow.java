package com.nextzenorbit.app.feature.walkthrough.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.databinding.ComponentWalkthroughOrbitModuleRowBinding;
import com.nextzenorbit.app.feature.walkthrough.model.OrbitModuleItem;

/**
 * Non-interactive featured module row displayed inside {@link OrbitModulesCard}.
 */
public class OrbitModuleRow extends FrameLayout {

    private final ComponentWalkthroughOrbitModuleRowBinding binding;

    public OrbitModuleRow(@NonNull Context context) {
        this(context, null);
    }

    public OrbitModuleRow(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public OrbitModuleRow(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = ComponentWalkthroughOrbitModuleRowBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
    }

    /**
     * Binds title and description text for this Orbit module row.
     */
    public void bind(@NonNull OrbitModuleItem item) {
        binding.tvModuleTitle.setText(item.getTitleRes());
        binding.tvModuleDescription.setText(item.getDescriptionRes());
    }
}
