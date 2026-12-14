package com.nextzenorbit.app.feature.legal.ui;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentLegalBackBarBinding;

/**
 * Shared controller binding back-bar label, accessibility description, press scale feedback,
 * and click dispatch for Legal &amp; Policies screens.
 */
public final class LegalBackBar {

    private static final float PRESS_SCALE = 0.96f;

    private LegalBackBar() {
    }

    /**
     * Configures {@code binding} with the specified label, content description, and click action.
     */
    public static void bind(
            @NonNull ComponentLegalBackBarBinding binding,
            @StringRes int labelRes,
            @StringRes int contentDescriptionRes,
            @NonNull Runnable onBackClicked
    ) {
        binding.tvLegalBackLabel.setText(labelRes);
        binding.btnLegalBack.setContentDescription(
                binding.getRoot().getContext().getString(contentDescriptionRes)
        );
        UiUtils.attachPressScaleFeedback(binding.btnLegalBack, PRESS_SCALE);
        binding.btnLegalBack.setOnClickListener(v -> onBackClicked.run());
    }
}
