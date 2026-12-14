package com.nextzenorbit.app.feature.legal.ui;

import android.content.Context;
import android.graphics.Color;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.databinding.ComponentLegalContactCardBinding;
import com.nextzenorbit.app.feature.legal.model.PolicyContactInfo;

/**
 * Reusable horizontal contact card shared across all legal policy screens, supporting
 * safe email wrapping, mailto intents, and clipboard fallback when no mail client is installed.
 */
public class PolicyContactCard extends FrameLayout {

    private final ComponentLegalContactCardBinding binding;

    public PolicyContactCard(@NonNull Context context) {
        this(context, null);
    }

    public PolicyContactCard(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PolicyContactCard(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = ComponentLegalContactCardBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
    }

    public void bind(@NonNull PolicyContactInfo contactInfo) {
        Context context = getContext();
        binding.ivContactIcon.setImageResource(contactInfo.getIconRes());
        binding.tvContactTitle.setText(contactInfo.getTitleRes());

        String fullDescription = context.getString(contactInfo.getDescriptionRes());
        String email = context.getString(contactInfo.getEmailRes());
        binding.tvContactDescription.setText(
                PolicySpannableHelper.formatClickableEmail(
                        binding.legalContactCardContainer,
                        fullDescription,
                        email
                )
        );
        binding.tvContactDescription.setMovementMethod(LinkMovementMethod.getInstance());
        binding.tvContactDescription.setHighlightColor(Color.TRANSPARENT);
    }
}
