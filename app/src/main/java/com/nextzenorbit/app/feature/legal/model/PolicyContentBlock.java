package com.nextzenorbit.app.feature.legal.model;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/**
 * Structured content block rendered inside {@code PolicyDetailScreen}, supporting section headings,
 * paragraphs, highlighted disclosure cards, bullet items with bold prefixes, inline email links,
 * and internal inline policy navigation links.
 */
public final class PolicyContentBlock {

    public enum BlockType {
        HEADING,
        PARAGRAPH,
        BULLET_ITEM,
        HIGHLIGHT_CARD
    }

    @NonNull
    private final BlockType type;
    @DrawableRes
    private final int iconRes;
    @StringRes
    private final int headingRes;
    @StringRes
    private final int boldTextRes;
    @StringRes
    private final int bodyRes;
    @StringRes
    private final int emailLinkRes;
    @StringRes
    private final int policyLinkTextRes;
    @Nullable
    private final PolicyType policyLinkTarget;

    private PolicyContentBlock(
            @NonNull BlockType type,
            @DrawableRes int iconRes,
            @StringRes int headingRes,
            @StringRes int boldTextRes,
            @StringRes int bodyRes,
            @StringRes int emailLinkRes,
            @StringRes int policyLinkTextRes,
            @Nullable PolicyType policyLinkTarget
    ) {
        this.type = type;
        this.iconRes = iconRes;
        this.headingRes = headingRes;
        this.boldTextRes = boldTextRes;
        this.bodyRes = bodyRes;
        this.emailLinkRes = emailLinkRes;
        this.policyLinkTextRes = policyLinkTextRes;
        this.policyLinkTarget = policyLinkTarget;
    }

    @NonNull
    public static PolicyContentBlock heading(@StringRes int headingRes) {
        return new PolicyContentBlock(
                BlockType.HEADING, 0, headingRes, 0, 0, 0, 0, null
        );
    }

    @NonNull
    public static PolicyContentBlock paragraph(@StringRes int bodyRes) {
        return new PolicyContentBlock(
                BlockType.PARAGRAPH, 0, 0, 0, bodyRes, 0, 0, null
        );
    }

    @NonNull
    public static PolicyContentBlock paragraphWithEmail(
            @StringRes int bodyRes,
            @StringRes int emailLinkRes
    ) {
        return new PolicyContentBlock(
                BlockType.PARAGRAPH, 0, 0, 0, bodyRes, emailLinkRes, 0, null
        );
    }

    @NonNull
    public static PolicyContentBlock bullet(@StringRes int bodyRes) {
        return new PolicyContentBlock(
                BlockType.BULLET_ITEM, 0, 0, 0, bodyRes, 0, 0, null
        );
    }

    @NonNull
    public static PolicyContentBlock bulletWithBoldPrefix(
            @StringRes int boldPrefixRes,
            @StringRes int bodyRes
    ) {
        return new PolicyContentBlock(
                BlockType.BULLET_ITEM, 0, 0, boldPrefixRes, bodyRes, 0, 0, null
        );
    }

    @NonNull
    public static PolicyContentBlock highlightCard(
            @DrawableRes int iconRes,
            @StringRes int headingRes,
            @StringRes int boldStatementRes,
            @StringRes int supportingBodyRes,
            @StringRes int policyLinkTextRes,
            @Nullable PolicyType policyLinkTarget
    ) {
        return new PolicyContentBlock(
                BlockType.HIGHLIGHT_CARD,
                iconRes,
                headingRes,
                boldStatementRes,
                supportingBodyRes,
                0,
                policyLinkTextRes,
                policyLinkTarget
        );
    }

    @NonNull
    public BlockType getType() {
        return type;
    }

    @DrawableRes
    public int getIconRes() {
        return iconRes;
    }

    @StringRes
    public int getHeadingRes() {
        return headingRes;
    }

    @StringRes
    public int getBoldTextRes() {
        return boldTextRes;
    }

    @StringRes
    public int getBodyRes() {
        return bodyRes;
    }

    @StringRes
    public int getEmailLinkRes() {
        return emailLinkRes;
    }

    @StringRes
    public int getPolicyLinkTextRes() {
        return policyLinkTextRes;
    }

    @Nullable
    public PolicyType getPolicyLinkTarget() {
        return policyLinkTarget;
    }
}
