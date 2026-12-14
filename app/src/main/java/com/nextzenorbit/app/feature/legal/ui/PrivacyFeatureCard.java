package com.nextzenorbit.app.feature.legal.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.ImageViewCompat;

import com.nextzenorbit.app.databinding.ComponentPrivacyFeatureCardBinding;
import com.nextzenorbit.app.feature.legal.model.PrivacyFeatureItem;

/**
 * Non-interactive horizontal privacy highlight card displaying a circular tinted icon,
 * title, and short explanation inside the Privacy Policy screen.
 */
public class PrivacyFeatureCard extends FrameLayout {

    private static final int CIRCLE_BG_ALPHA = 38;

    private final ComponentPrivacyFeatureCardBinding binding;

    public PrivacyFeatureCard(@NonNull Context context) {
        this(context, null);
    }

    public PrivacyFeatureCard(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PrivacyFeatureCard(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = ComponentPrivacyFeatureCardBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
    }

    public void bind(@NonNull PrivacyFeatureItem item) {
        int accentColor = ContextCompat.getColor(getContext(), item.getAccentColorRes());
        int circleBgColor = Color.argb(
                CIRCLE_BG_ALPHA,
                Color.red(accentColor),
                Color.green(accentColor),
                Color.blue(accentColor)
        );
        ViewCompat.setBackgroundTintList(
                binding.flPrivacyFeatureIconCircle,
                ColorStateList.valueOf(circleBgColor)
        );
        binding.ivPrivacyFeatureIcon.setImageResource(item.getIconRes());
        ImageViewCompat.setImageTintList(
                binding.ivPrivacyFeatureIcon,
                ColorStateList.valueOf(accentColor)
        );
        binding.tvPrivacyFeatureTitle.setText(item.getTitleRes());
        binding.tvPrivacyFeatureDescription.setText(item.getDescriptionRes());
    }
}
