package com.nextzenorbit.app.feature.legal.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/**
 * Complete offline legal document descriptor containing header metadata, optional feature cards,
 * ordered body blocks, and contact card details.
 */
public final class PolicyDocument {

    @NonNull
    private final PolicyItem item;
    @NonNull
    private final List<PrivacyFeatureItem> featureCards;
    @NonNull
    private final List<PolicyContentBlock> blocks;
    @Nullable
    private final PolicyContactInfo contactInfo;

    public PolicyDocument(
            @NonNull PolicyItem item,
            @NonNull List<PrivacyFeatureItem> featureCards,
            @NonNull List<PolicyContentBlock> blocks,
            @Nullable PolicyContactInfo contactInfo
    ) {
        this.item = item;
        this.featureCards = featureCards;
        this.blocks = blocks;
        this.contactInfo = contactInfo;
    }

    @NonNull
    public PolicyItem getItem() {
        return item;
    }

    @NonNull
    public List<PrivacyFeatureItem> getFeatureCards() {
        return featureCards;
    }

    @NonNull
    public List<PolicyContentBlock> getBlocks() {
        return blocks;
    }

    @Nullable
    public PolicyContactInfo getContactInfo() {
        return contactInfo;
    }
}
