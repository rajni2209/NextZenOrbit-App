package com.nextzenorbit.app.feature.legal.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.LayoutPolicyDetailBinding;
import com.nextzenorbit.app.feature.legal.model.PolicyContactInfo;
import com.nextzenorbit.app.feature.legal.model.PolicyContentBlock;
import com.nextzenorbit.app.feature.legal.model.PolicyDocument;
import com.nextzenorbit.app.feature.legal.model.PolicyItem;
import com.nextzenorbit.app.feature.legal.model.PolicyType;
import com.nextzenorbit.app.feature.legal.model.PrivacyFeatureItem;

import java.util.List;

/**
 * Reusable policy detail view rendering document heading, last updated date, optional privacy
 * feature cards, structured sections (headings, paragraphs, highlighted disclosure cards, bullet
 * lists, inline links), and the shared contact card inside one vertical scroll container.
 */
public class PolicyDetailScreen extends FrameLayout {

    /**
     * Listener notified when an internal inline policy reference (e.g., Refund Policy) is tapped.
     */
    public interface OnInlinePolicyLinkListener {
        void onPolicyLinkClicked(@NonNull PolicyType targetType);
    }

    private static final long HEADER_ENTRANCE_MS = 220L;

    private final LayoutPolicyDetailBinding binding;
    private final int baseDetailScrollPaddingBottom;
    private final int primaryTextColor;
    private final int secondaryTextColor;
    private final int brandSecondaryColor;
    private final float headingTextSizePx;
    private final float bodyTextSizePx;
    private final int sectionGapPx;
    private final int itemGapPx;
    private final int bulletMarginStartPx;
    private final int bulletMarginEndPx;
    @Nullable
    private Runnable onBackClicked;

    public PolicyDetailScreen(@NonNull Context context) {
        this(context, null);
    }

    public PolicyDetailScreen(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PolicyDetailScreen(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        primaryTextColor = ContextCompat.getColor(context, R.color.home_text_primary);
        secondaryTextColor = ContextCompat.getColor(context, R.color.home_text_secondary);
        brandSecondaryColor = ContextCompat.getColor(context, R.color.brand_secondary);
        headingTextSizePx = getResources().getDimension(R.dimen.legal_detail_heading_size);
        bodyTextSizePx = getResources().getDimension(R.dimen.legal_body_text_size);
        sectionGapPx = getResources().getDimensionPixelSize(R.dimen.legal_section_gap);
        itemGapPx = getResources().getDimensionPixelSize(R.dimen.spacing_sm);
        bulletMarginStartPx = getResources().getDimensionPixelSize(R.dimen.spacing_xs);
        bulletMarginEndPx = getResources().getDimensionPixelSize(R.dimen.spacing_sm);

        binding = LayoutPolicyDetailBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
        );
        baseDetailScrollPaddingBottom = binding.nsvPolicyDetail.getPaddingBottom();
        LegalBackBar.bind(
                binding.includePolicyBackBar,
                R.string.action_back_to_legal,
                R.string.cd_policy_back,
                () -> {
                    if (onBackClicked != null) {
                        onBackClicked.run();
                    }
                }
        );
    }

    public void setOnBackClicked(@Nullable Runnable onBackClicked) {
        this.onBackClicked = onBackClicked;
    }

    /**
     * Binds a complete offline {@link PolicyDocument} and resets or prepares scroll state.
     */
    public void bindDocument(
            @NonNull PolicyDocument document,
            @Nullable OnInlinePolicyLinkListener linkListener
    ) {
        PolicyItem item = document.getItem();
        binding.ivPolicyDetailIcon.setImageResource(item.getIconRes());
        binding.tvPolicyDetailTitle.setText(item.getDetailTitleRes());
        binding.tvPolicyLastUpdated.setText(item.getLastUpdatedRes());
        binding.nsvPolicyDetail.scrollTo(0, 0);

        bindFeatureCards(document.getFeatureCards());
        bindContentBlocks(document.getBlocks(), linkListener);
        bindContactCard(document.getContactInfo());
    }

    public int getContentScrollY() {
        return binding.nsvPolicyDetail.getScrollY();
    }

    public void restoreScrollY(int scrollY) {
        binding.nsvPolicyDetail.post(() -> binding.nsvPolicyDetail.scrollTo(0, Math.max(0, scrollY)));
    }

    public void playHeaderEntrance(boolean animate) {
        cancelEntranceAnimations();
        if (!animate) {
            binding.llPolicyTitleHeader.setAlpha(1f);
            binding.llPolicyFeatureCards.setAlpha(1f);
            return;
        }
        binding.llPolicyTitleHeader.setAlpha(0f);
        binding.llPolicyTitleHeader.animate()
                .alpha(1f)
                .setDuration(HEADER_ENTRANCE_MS)
                .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                .start();

        if (binding.llPolicyFeatureCards.getVisibility() == View.VISIBLE) {
            binding.llPolicyFeatureCards.setAlpha(0f);
            binding.llPolicyFeatureCards.animate()
                    .alpha(1f)
                    .setStartDelay(50L)
                    .setDuration(HEADER_ENTRANCE_MS)
                    .setInterpolator(UiUtils.DECELERATE_INTERPOLATOR)
                    .start();
        }
    }

    public void cancelEntranceAnimations() {
        binding.llPolicyTitleHeader.animate().cancel();
        binding.llPolicyFeatureCards.animate().cancel();
    }

    public void applyBottomInset(int bottomInsetPx) {
        binding.nsvPolicyDetail.setPaddingRelative(
                binding.nsvPolicyDetail.getPaddingStart(),
                binding.nsvPolicyDetail.getPaddingTop(),
                binding.nsvPolicyDetail.getPaddingEnd(),
                baseDetailScrollPaddingBottom + Math.max(0, bottomInsetPx)
        );
    }

    private void bindFeatureCards(@NonNull List<PrivacyFeatureItem> featureCards) {
        LinearLayout container = binding.llPolicyFeatureCards;
        container.removeAllViews();

        if (featureCards.isEmpty()) {
            container.setVisibility(View.GONE);
            return;
        }

        container.setVisibility(View.VISIBLE);
        int gap = getResources().getDimensionPixelSize(R.dimen.legal_card_gap);
        for (int i = 0; i < featureCards.size(); i++) {
            PrivacyFeatureCard card = new PrivacyFeatureCard(getContext());
            card.bind(featureCards.get(i));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            if (i > 0) {
                params.topMargin = gap;
            }
            card.setLayoutParams(params);
            container.addView(card);
        }
    }

    private void bindContentBlocks(
            @NonNull List<PolicyContentBlock> blocks,
            @Nullable OnInlinePolicyLinkListener linkListener
    ) {
        LinearLayout container = binding.llPolicyBlocksContainer;
        container.removeAllViews();

        if (blocks.isEmpty()) {
            container.setVisibility(View.GONE);
            return;
        }

        container.setVisibility(View.VISIBLE);

        for (int i = 0; i < blocks.size(); i++) {
            PolicyContentBlock prev = i > 0 ? blocks.get(i - 1) : null;
            View blockView = createBlockView(blocks.get(i), prev, linkListener);
            container.addView(blockView);
        }
    }

    private void bindContactCard(@Nullable PolicyContactInfo contactInfo) {
        if (contactInfo == null) {
            binding.policyContactCard.setVisibility(View.GONE);
            return;
        }
        binding.policyContactCard.setVisibility(View.VISIBLE);
        binding.policyContactCard.bind(contactInfo);
    }

    @NonNull
    private View createBlockView(
            @NonNull PolicyContentBlock block,
            @Nullable PolicyContentBlock previousBlock,
            @Nullable OnInlinePolicyLinkListener linkListener
    ) {
        int topGap = resolveTopGap(block.getType(), previousBlock);
        switch (block.getType()) {
            case HEADING:
                return createHeadingView(block, topGap);
            case HIGHLIGHT_CARD:
                return createHighlightCardView(block, topGap, linkListener);
            case BULLET_ITEM:
                return createBulletView(block, topGap);
            case PARAGRAPH:
            default:
                return createParagraphView(block, topGap);
        }
    }

    private int resolveTopGap(
            @NonNull PolicyContentBlock.BlockType currentType,
            @Nullable PolicyContentBlock previousBlock
    ) {
        if (previousBlock == null) {
            return 0;
        }
        if (currentType == PolicyContentBlock.BlockType.HEADING
                || currentType == PolicyContentBlock.BlockType.HIGHLIGHT_CARD) {
            return sectionGapPx;
        }
        return itemGapPx;
    }

    @NonNull
    private View createHeadingView(@NonNull PolicyContentBlock block, int topGapPx) {
        TextView headingView = new TextView(getContext());
        headingView.setText(block.getHeadingRes());
        headingView.setTextColor(primaryTextColor);
        headingView.setTextSize(TypedValue.COMPLEX_UNIT_PX, headingTextSizePx);
        headingView.setTypeface(headingView.getTypeface(), Typeface.BOLD);
        headingView.setLineSpacing(0f, 1.25f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = topGapPx;
        headingView.setLayoutParams(params);
        return headingView;
    }

    @NonNull
    private View createHighlightCardView(
            @NonNull PolicyContentBlock block,
            int topGapPx,
            @Nullable OnInlinePolicyLinkListener linkListener
    ) {
        PolicyHighlightCard highlightCard = new PolicyHighlightCard(getContext());
        highlightCard.bind(block, linkListener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = topGapPx;
        highlightCard.setLayoutParams(params);
        return highlightCard;
    }

    @NonNull
    private View createBulletView(@NonNull PolicyContentBlock block, int topGapPx) {
        Context context = getContext();
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowParams.topMargin = topGapPx;
        row.setLayoutParams(rowParams);

        TextView bulletDot = new TextView(context);
        bulletDot.setText("•");
        bulletDot.setTextColor(brandSecondaryColor);
        bulletDot.setTextSize(TypedValue.COMPLEX_UNIT_PX, bodyTextSizePx);
        bulletDot.setTypeface(bulletDot.getTypeface(), Typeface.BOLD);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        dotParams.setMarginStart(bulletMarginStartPx);
        dotParams.setMarginEnd(bulletMarginEndPx);
        bulletDot.setLayoutParams(dotParams);

        TextView bodyView = createBaseBodyTextView();
        String fullText = context.getString(block.getBodyRes());
        if (block.getBoldTextRes() != 0) {
            String boldPrefix = context.getString(block.getBoldTextRes());
            bodyView.setText(PolicySpannableHelper.formatBoldPrefix(context, fullText, boldPrefix));
        } else {
            bodyView.setText(fullText);
        }
        bodyView.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        ));

        row.addView(bulletDot);
        row.addView(bodyView);
        return row;
    }

    @NonNull
    private View createParagraphView(@NonNull PolicyContentBlock block, int topGapPx) {
        Context context = getContext();
        TextView bodyView = createBaseBodyTextView();
        String fullText = context.getString(block.getBodyRes());
        if (block.getEmailLinkRes() != 0) {
            String email = context.getString(block.getEmailLinkRes());
            bodyView.setText(PolicySpannableHelper.formatClickableEmail(this, fullText, email));
            bodyView.setMovementMethod(LinkMovementMethod.getInstance());
            bodyView.setHighlightColor(Color.TRANSPARENT);
        } else {
            bodyView.setText(fullText);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = topGapPx;
        bodyView.setLayoutParams(params);
        return bodyView;
    }

    @NonNull
    private TextView createBaseBodyTextView() {
        TextView bodyView = new TextView(getContext());
        bodyView.setTextColor(secondaryTextColor);
        bodyView.setTextSize(TypedValue.COMPLEX_UNIT_PX, bodyTextSizePx);
        bodyView.setLineSpacing(0f, 1.48f);
        return bodyView;
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelEntranceAnimations();
        super.onDetachedFromWindow();
    }
}
