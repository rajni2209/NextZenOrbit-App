package com.nextzenorbit.app.feature.legal.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentLegalPolicyCardBinding;
import com.nextzenorbit.app.feature.legal.model.PolicyItem;

/**
 * Clickable legal policy card displaying a pink outline icon inside a translucent container,
 * policy title, supporting description, and right chevron with lightweight press feedback.
 */
public class PolicyCardView extends FrameLayout {

    private static final float PRESS_SCALE = 0.97f;

    private final ComponentLegalPolicyCardBinding binding;

    public PolicyCardView(@NonNull Context context) {
        this(context, null);
    }

    public PolicyCardView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PolicyCardView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        binding = ComponentLegalPolicyCardBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
        UiUtils.attachPressScaleFeedback(binding.legalPolicyCardContainer, PRESS_SCALE);
    }

    /**
     * Binds policy metadata and sets click handling for navigating to the corresponding detail screen.
     */
    public void bind(@NonNull PolicyItem item, @NonNull Runnable onClicked) {
        binding.ivLegalCardIcon.setImageResource(item.getIconRes());
        binding.tvLegalCardTitle.setText(item.getTitleRes());
        binding.tvLegalCardDescription.setText(item.getDescriptionRes());
        binding.legalPolicyCardContainer.setOnClickListener(v -> onClicked.run());
    }
}
