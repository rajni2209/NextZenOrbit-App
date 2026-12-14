package com.nextzenorbit.app.feature.legal.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nextzenorbit.app.R;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Centralized configuration of legal policy documents exposed in the Legal & Policies screen.
 */
public final class LegalConfig {

    private static final List<PolicyItem> POLICIES = Collections.unmodifiableList(
            Arrays.asList(
                    new PolicyItem(
                            PolicyType.TERMS_OF_SERVICE,
                            R.drawable.ic_feature_resume,
                            R.string.policy_terms_title,
                            R.string.policy_terms_title,
                            R.string.policy_terms_desc,
                            R.string.terms_last_updated
                    ),
                    new PolicyItem(
                            PolicyType.PRIVACY_POLICY,
                            R.drawable.ic_shield_check,
                            R.string.policy_privacy_title,
                            R.string.policy_privacy_title,
                            R.string.policy_privacy_desc,
                            R.string.privacy_last_updated
                    ),
                    new PolicyItem(
                            PolicyType.REFUND_POLICY,
                            R.drawable.ic_wallet_outline,
                            R.string.policy_refund_title,
                            R.string.policy_refund_title,
                            R.string.policy_refund_desc,
                            R.string.refund_last_updated
                    ),
                    new PolicyItem(
                            PolicyType.COMPLIANCE,
                            R.drawable.ic_scale_outline,
                            R.string.policy_compliance_title,
                            R.string.policy_compliance_detail_title,
                            R.string.policy_compliance_desc,
                            R.string.compliance_last_updated
                    )
            )
    );

    private LegalConfig() {
        // Utility holder
    }

    @NonNull
    public static List<PolicyItem> getPolicies() {
        return POLICIES;
    }

    @Nullable
    public static PolicyItem findPolicy(@NonNull PolicyType type) {
        for (PolicyItem item : POLICIES) {
            if (item.getType() == type) {
                return item;
            }
        }
        return null;
    }
}
