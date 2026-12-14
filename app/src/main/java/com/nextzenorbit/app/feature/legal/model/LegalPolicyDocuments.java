package com.nextzenorbit.app.feature.legal.model;

import androidx.annotation.NonNull;

import com.nextzenorbit.app.R;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Offline registry supplying the complete legal documents for Terms of Service, Privacy Policy,
 * Refund Policy, and Compliance & Legal Disclosures.
 */
public final class LegalPolicyDocuments {

    private static final Map<PolicyType, PolicyDocument> DOCUMENTS = buildDocuments();

    private LegalPolicyDocuments() {
        // Utility holder
    }

    @NonNull
    public static PolicyDocument getDocument(@NonNull PolicyType type) {
        PolicyDocument document = DOCUMENTS.get(type);
        if (document == null) {
            throw new IllegalArgumentException("Missing policy document for type: " + type);
        }
        return document;
    }

    @NonNull
    private static Map<PolicyType, PolicyDocument> buildDocuments() {
        Map<PolicyType, PolicyDocument> map = new EnumMap<>(PolicyType.class);
        map.put(PolicyType.TERMS_OF_SERVICE, createTermsDocument());
        map.put(PolicyType.PRIVACY_POLICY, createPrivacyDocument());
        map.put(PolicyType.REFUND_POLICY, createRefundDocument());
        map.put(PolicyType.COMPLIANCE, createComplianceDocument());
        return Collections.unmodifiableMap(map);
    }

    @NonNull
    private static PolicyDocument createTermsDocument() {
        PolicyItem item = requireItem(PolicyType.TERMS_OF_SERVICE);
        return new PolicyDocument(
                item,
                Collections.emptyList(),
                Collections.unmodifiableList(Arrays.asList(
                        PolicyContentBlock.heading(R.string.terms_s1_heading),
                        PolicyContentBlock.paragraph(R.string.terms_s1_body),

                        PolicyContentBlock.heading(R.string.terms_s2_heading),
                        PolicyContentBlock.paragraph(R.string.terms_s2_body),

                        PolicyContentBlock.highlightCard(
                                R.drawable.ic_info_circle,
                                R.string.terms_s3_heading,
                                R.string.terms_s3_bold,
                                R.string.terms_s3_body,
                                0,
                                null
                        ),

                        PolicyContentBlock.heading(R.string.terms_s4_heading),
                        PolicyContentBlock.bullet(R.string.terms_s4_b1),
                        PolicyContentBlock.bullet(R.string.terms_s4_b2),
                        PolicyContentBlock.bullet(R.string.terms_s4_b3),
                        PolicyContentBlock.bullet(R.string.terms_s4_b4),

                        PolicyContentBlock.heading(R.string.terms_s5_heading),
                        PolicyContentBlock.paragraph(R.string.terms_s5_body),

                        PolicyContentBlock.highlightCard(
                                R.drawable.ic_wallet_outline,
                                R.string.terms_s6_heading,
                                R.string.terms_s6_bold,
                                R.string.terms_s6_body,
                                R.string.terms_s6_link_text,
                                PolicyType.REFUND_POLICY
                        ),

                        PolicyContentBlock.heading(R.string.terms_s7_heading),
                        PolicyContentBlock.paragraph(R.string.terms_s7_body),

                        PolicyContentBlock.heading(R.string.terms_s8_heading),
                        PolicyContentBlock.paragraph(R.string.terms_s8_body),

                        PolicyContentBlock.heading(R.string.terms_s9_heading),
                        PolicyContentBlock.paragraph(R.string.terms_s9_body)
                )),
                new PolicyContactInfo(
                        R.drawable.ic_mail_outline,
                        R.string.terms_contact_title,
                        R.string.terms_contact_body,
                        R.string.legal_email_support
                )
        );
    }

    @NonNull
    private static PolicyDocument createPrivacyDocument() {
        PolicyItem item = requireItem(PolicyType.PRIVACY_POLICY);
        return new PolicyDocument(
                item,
                Collections.unmodifiableList(Arrays.asList(
                        new PrivacyFeatureItem(
                                R.drawable.ic_shield_check,
                                R.color.brand_secondary,
                                R.string.privacy_card_protection_title,
                                R.string.privacy_card_protection_desc
                        ),
                        new PrivacyFeatureItem(
                                R.drawable.ic_lock_outline,
                                R.color.brand_purple,
                                R.string.privacy_card_storage_title,
                                R.string.privacy_card_storage_desc
                        ),
                        new PrivacyFeatureItem(
                                R.drawable.ic_eye_outline,
                                R.color.brand_cyan,
                                R.string.privacy_card_transparency_title,
                                R.string.privacy_card_transparency_desc
                        )
                )),
                Collections.unmodifiableList(Arrays.asList(
                        PolicyContentBlock.heading(R.string.privacy_s1_heading),
                        PolicyContentBlock.paragraph(R.string.privacy_s1_intro),
                        PolicyContentBlock.bulletWithBoldPrefix(
                                R.string.privacy_s1_b1_label,
                                R.string.privacy_s1_b1_body
                        ),
                        PolicyContentBlock.bulletWithBoldPrefix(
                                R.string.privacy_s1_b2_label,
                                R.string.privacy_s1_b2_body
                        ),
                        PolicyContentBlock.bulletWithBoldPrefix(
                                R.string.privacy_s1_b3_label,
                                R.string.privacy_s1_b3_body
                        ),

                        PolicyContentBlock.heading(R.string.privacy_s2_heading),
                        PolicyContentBlock.paragraph(R.string.privacy_s2_intro),
                        PolicyContentBlock.bullet(R.string.privacy_s2_b1),
                        PolicyContentBlock.bullet(R.string.privacy_s2_b2),
                        PolicyContentBlock.bullet(R.string.privacy_s2_b3),
                        PolicyContentBlock.bullet(R.string.privacy_s2_b4),
                        PolicyContentBlock.bullet(R.string.privacy_s2_b5),
                        PolicyContentBlock.bullet(R.string.privacy_s2_b6),

                        PolicyContentBlock.heading(R.string.privacy_s3_heading),
                        PolicyContentBlock.paragraph(R.string.privacy_s3_intro),
                        PolicyContentBlock.bulletWithBoldPrefix(
                                R.string.privacy_s3_b1_label,
                                R.string.privacy_s3_b1_body
                        ),
                        PolicyContentBlock.bulletWithBoldPrefix(
                                R.string.privacy_s3_b2_label,
                                R.string.privacy_s3_b2_body
                        ),
                        PolicyContentBlock.bulletWithBoldPrefix(
                                R.string.privacy_s3_b3_label,
                                R.string.privacy_s3_b3_body
                        ),

                        PolicyContentBlock.heading(R.string.privacy_s4_heading),
                        PolicyContentBlock.paragraphWithEmail(
                                R.string.privacy_s4_body,
                                R.string.legal_email_privacy
                        ),

                        PolicyContentBlock.heading(R.string.privacy_s5_heading),
                        PolicyContentBlock.paragraph(R.string.privacy_s5_body)
                )),
                new PolicyContactInfo(
                        R.drawable.ic_mail_outline,
                        R.string.privacy_contact_title,
                        R.string.privacy_contact_body,
                        R.string.legal_email_privacy
                )
        );
    }

    @NonNull
    private static PolicyDocument createRefundDocument() {
        PolicyItem item = requireItem(PolicyType.REFUND_POLICY);
        return new PolicyDocument(
                item,
                Collections.emptyList(),
                Collections.unmodifiableList(Arrays.asList(
                        PolicyContentBlock.paragraph(R.string.refund_intro),

                        PolicyContentBlock.highlightCard(
                                R.drawable.ic_wallet_outline,
                                R.string.refund_s1_heading,
                                R.string.refund_s1_bold,
                                R.string.refund_s1_body,
                                0,
                                null
                        ),

                        PolicyContentBlock.heading(R.string.refund_s2_heading),
                        PolicyContentBlock.paragraph(R.string.refund_s2_body),

                        PolicyContentBlock.heading(R.string.refund_s3_heading),
                        PolicyContentBlock.paragraph(R.string.refund_s3_body),

                        PolicyContentBlock.heading(R.string.refund_s4_heading),
                        PolicyContentBlock.paragraph(R.string.refund_s4_body)
                )),
                new PolicyContactInfo(
                        R.drawable.ic_mail_outline,
                        R.string.refund_contact_title,
                        R.string.refund_contact_body,
                        R.string.legal_email_support
                )
        );
    }

    @NonNull
    private static PolicyDocument createComplianceDocument() {
        PolicyItem item = requireItem(PolicyType.COMPLIANCE);
        return new PolicyDocument(
                item,
                Collections.emptyList(),
                Collections.unmodifiableList(Arrays.asList(
                        PolicyContentBlock.heading(R.string.compliance_s1_heading),
                        PolicyContentBlock.paragraph(R.string.compliance_s1_body),

                        PolicyContentBlock.highlightCard(
                                R.drawable.ic_scale_outline,
                                R.string.compliance_s2_heading,
                                R.string.compliance_s2_bold,
                                R.string.compliance_s2_body,
                                0,
                                null
                        ),

                        PolicyContentBlock.heading(R.string.compliance_s3_heading),
                        PolicyContentBlock.paragraph(R.string.compliance_s3_body),

                        PolicyContentBlock.heading(R.string.compliance_s4_heading),
                        PolicyContentBlock.paragraph(R.string.compliance_s4_body)
                )),
                new PolicyContactInfo(
                        R.drawable.ic_mail_outline,
                        R.string.compliance_contact_title,
                        R.string.compliance_contact_body,
                        R.string.legal_email_legal
                )
        );
    }

    @NonNull
    private static PolicyItem requireItem(@NonNull PolicyType type) {
        PolicyItem item = LegalConfig.findPolicy(type);
        if (item == null) {
            throw new IllegalStateException("Missing PolicyItem for type: " + type);
        }
        return item;
    }
}
