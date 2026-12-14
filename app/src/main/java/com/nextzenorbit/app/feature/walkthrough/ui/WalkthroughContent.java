package com.nextzenorbit.app.feature.walkthrough.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Interpolator;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.feature.walkthrough.model.WalkthroughPageConfig;
import com.nextzenorbit.app.feature.walkthrough.state.WalkthroughUiState;

/**
 * Scrollable walkthrough viewport hosting individual walkthrough pages and coordinating
 * smooth horizontal slide-and-fade transitions between screens.
 */
public class WalkthroughContent extends FrameLayout {

    private static final long PAGE_TRANSITION_MS = 290L;

    /**
     * Notifies the host when a page transition starts or ends so duplicate taps are prevented.
     */
    public interface TransitionListener {
        void onTransitionStateChanged(boolean inProgress);
    }

    private final Interpolator transitionInterpolator = new FastOutSlowInInterpolator();

    @Nullable
    private NestedScrollView currentScrollContainer;
    @Nullable
    private String currentPageId;
    @Nullable
    private AnimatorSet activeAnimator;
    @Nullable
    private TransitionListener transitionListener;

    public WalkthroughContent(@NonNull Context context) {
        this(context, null);
    }

    public WalkthroughContent(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public WalkthroughContent(
            @NonNull Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr
    ) {
        super(context, attrs, defStyleAttr);
        setClipChildren(true);
        setClipToPadding(true);
    }

    public void setTransitionListener(@Nullable TransitionListener listener) {
        this.transitionListener = listener;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return activeAnimator != null || super.onInterceptTouchEvent(ev);
    }

    /**
     * Displays the requested walkthrough page, animating horizontally according to
     * {@code transitionDirection} when animations are enabled.
     */
    public void renderPage(@NonNull WalkthroughPageConfig page, int transitionDirection) {
        if (page.getId().equals(currentPageId) && currentScrollContainer != null) {
            return;
        }

        NestedScrollView incomingContainer = createScrollablePageContainer(createPageView(page));
        NestedScrollView outgoingContainer = currentScrollContainer;
        currentPageId = page.getId();
        currentScrollContainer = incomingContainer;

        boolean canAnimate = outgoingContainer != null
                && transitionDirection != WalkthroughUiState.DIRECTION_NONE
                && getWidth() > 0
                && UiUtils.areAnimationsEnabled(getContext());

        if (!canAnimate) {
            cancelActiveTransition();
            cancelPageAnimations(outgoingContainer);
            removeAllViews();
            addView(incomingContainer);
            incomingContainer.scrollTo(0, 0);
            triggerPageEntrance(incomingContainer);
            notifyTransitionState(false);
            return;
        }

        cancelActiveTransition();
        cancelPageAnimations(outgoingContainer);
        float slideDistance = getWidth() * (transitionDirection >= 0 ? 1f : -1f);
        incomingContainer.setTranslationX(slideDistance);
        incomingContainer.setAlpha(0f);
        addView(incomingContainer);
        incomingContainer.scrollTo(0, 0);

        notifyTransitionState(true);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(outgoingContainer, View.TRANSLATION_X, 0f, -slideDistance),
                ObjectAnimator.ofFloat(outgoingContainer, View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(incomingContainer, View.TRANSLATION_X, slideDistance, 0f),
                ObjectAnimator.ofFloat(incomingContainer, View.ALPHA, 0f, 1f)
        );
        set.setDuration(PAGE_TRANSITION_MS);
        set.setInterpolator(transitionInterpolator);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                finalizePageSwap(outgoingContainer, incomingContainer);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                finalizePageSwap(outgoingContainer, incomingContainer);
            }
        });
        activeAnimator = set;
        set.start();
    }

    private void finalizePageSwap(
            @NonNull NestedScrollView outgoingContainer,
            @NonNull NestedScrollView incomingContainer
    ) {
        activeAnimator = null;
        removeView(outgoingContainer);
        incomingContainer.setTranslationX(0f);
        incomingContainer.setAlpha(1f);
        notifyTransitionState(false);
        triggerPageEntrance(incomingContainer);
    }

    private void triggerPageEntrance(@NonNull NestedScrollView scrollContainer) {
        if (scrollContainer.getChildCount() > 0) {
            View pageView = scrollContainer.getChildAt(0);
            if (pageView instanceof WalkthroughPageScreen) {
                ((WalkthroughPageScreen) pageView).onScreenBecameActive();
            }
        }
    }

    private void cancelPageAnimations(@Nullable NestedScrollView scrollContainer) {
        if (scrollContainer != null && scrollContainer.getChildCount() > 0) {
            View pageView = scrollContainer.getChildAt(0);
            if (pageView instanceof WalkthroughPageScreen) {
                ((WalkthroughPageScreen) pageView).cancelPageAnimations();
            }
        }
    }

    @NonNull
    private NestedScrollView createScrollablePageContainer(@NonNull View contentView) {
        NestedScrollView scrollView = new NestedScrollView(getContext());
        scrollView.setLayoutParams(new LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
        ));
        scrollView.setFillViewport(true);
        scrollView.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.addView(
                contentView,
                new NestedScrollView.LayoutParams(
                        LayoutParams.MATCH_PARENT,
                        LayoutParams.WRAP_CONTENT
                )
        );
        return scrollView;
    }

    @NonNull
    private View createPageView(@NonNull WalkthroughPageConfig page) {
        switch (page.getType()) {
            case AI_PLATFORM:
                return new AIPlatformScreen(getContext());
            case ANALYTICS:
                AnalyticsScreen analyticsScreen = new AnalyticsScreen(getContext());
                if (getWidth() > 0 && getHeight() > 0) {
                    analyticsScreen.adaptToViewport(getWidth(), getHeight());
                }
                return analyticsScreen;
            case INTEGRATIONS:
                IntegrationsScreen integrationsScreen = new IntegrationsScreen(getContext());
                if (getWidth() > 0 && getHeight() > 0) {
                    integrationsScreen.adaptToViewport(getWidth(), getHeight());
                }
                return integrationsScreen;
            case PREMIUM_FEATURES:
            default:
                return new PremiumFeaturesScreen(getContext());
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0 && currentScrollContainer != null
                && currentScrollContainer.getChildCount() > 0) {
            View activePage = currentScrollContainer.getChildAt(0);
            if (activePage instanceof WalkthroughPageScreen) {
                ((WalkthroughPageScreen) activePage).adaptToViewport(w, h);
            }
        }
    }

    private void cancelActiveTransition() {
        if (activeAnimator != null) {
            AnimatorSet animatorToCancel = activeAnimator;
            activeAnimator = null;
            animatorToCancel.removeAllListeners();
            animatorToCancel.cancel();
        }
    }

    private void notifyTransitionState(boolean inProgress) {
        if (transitionListener != null) {
            transitionListener.onTransitionStateChanged(inProgress);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelActiveTransition();
        cancelPageAnimations(currentScrollContainer);
        super.onDetachedFromWindow();
    }
}
