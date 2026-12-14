package com.nextzenorbit.app.feature.legal.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.databinding.ComponentLegalHighlightCardBinding;
import com.nextzenorbit.app.feature.legal.model.PolicyContentBlock;
import com.nextzenorbit.app.feature.legal.model.PolicyType;

/**
 * Highlighted disclosure card rendering key legal disclosures (such as No Job Guarantee and
 * No Refunds Policy) with an outline pink icon, bold emphasis sentence, supporting text, and
 * optional inline policy link.
 */
public class PolicyHighlightCard extends FrameLayout {

    private final ComponentLegalHighlightCardBinding binding;

    public PolicyHighlightCard(@NonNull Context context) {
        this(context, null);
    }

    public PolicyHighlightCard(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PolicyHighlightCard(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        binding = ComponentLegalHighlightCardBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
    }

    public void bind(
            @NonNull PolicyContentBlock block,
            @Nullable PolicyDetailScreen.OnInlinePolicyLinkListener linkListener
    ) {
        Context context = getContext();
        binding.ivHighlightIcon.setImageResource(block.getIconRes());
        binding.tvHighlightTitle.setText(block.getHeadingRes());

        LinearLayout bodyContainer = binding.llHighlightBodyContainer;
        bodyContainer.removeAllViews();

        if (block.getBoldTextRes() != 0) {
            TextView emphasisView = new TextView(context);
            emphasisView.setText(block.getBoldTextRes());
            emphasisView.setTextColor(ContextCompat.getColor(context, R.color.home_text_primary));
            emphasisView.setTextSize(
                    TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.legal_body_text_size)
            );
            emphasisView.setTypeface(emphasisView.getTypeface(), Typeface.BOLD);
            emphasisView.setLineSpacing(0f, 1.45f);
            bodyContainer.addView(emphasisView);
        }

        if (block.getBodyRes() != 0) {
            TextView bodyView = new TextView(context);
            String fullBody = context.getString(block.getBodyRes());
            PolicyType target = block.getPolicyLinkTarget();
            if (block.getPolicyLinkTextRes() != 0 && target != null && linkListener != null) {
                String linkLabel = context.getString(block.getPolicyLinkTextRes());
                bodyView.setText(PolicySpannableHelper.formatClickablePolicyLink(
                        context,
                        fullBody,
                        linkLabel,
                        () -> linkListener.onPolicyLinkClicked(target)
                ));
                bodyView.setMovementMethod(LinkMovementMethod.getInstance());
                bodyView.setHighlightColor(Color.TRANSPARENT);
            } else {
                bodyView.setText(fullBody);
            }
            bodyView.setTextColor(ContextCompat.getColor(context, R.color.home_text_secondary));
            bodyView.setTextSize(
                    TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.legal_body_text_size)
            );
            bodyView.setLineSpacing(0f, 1.45f);
            if (block.getBoldTextRes() != 0) {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.topMargin = getResources().getDimensionPixelSize(R.dimen.spacing_xs);
                bodyView.setLayoutParams(params);
            }
            bodyContainer.addView(bodyView);
        }
    }
}
