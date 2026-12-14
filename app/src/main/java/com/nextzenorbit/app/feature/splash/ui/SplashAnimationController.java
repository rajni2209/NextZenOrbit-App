package com.nextzenorbit.app.feature.splash.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.Keyframe;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.pm.ApplicationInfo;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.splashscreen.SplashScreenViewProvider;
import androidx.core.view.ViewCompat;
import androidx.core.view.animation.PathInterpolatorCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ActivityHomeBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates the 4-phase (~950ms) NextZen Orbit launch experience:
 * Phase 1 (0-200ms): Centered standalone logo on continuous background.
 * Phase 2 (200-450ms): Tilted elliptical orbital light reveal and subtle logo scale (1.0x -> 1.08x).
 * Phase 3 (450-750ms): Curved logo-to-header transition with 650-750ms crossfade into full logo.
 * Phase 4 (750-950ms): Smooth staggered entrance of header actions and hero section elements.
 */
public final class SplashAnimationController {

    private static final String TAG = "SplashAnimController";
    private static final long SPLASH_SAFETY_TIMEOUT_MS = 2000L;
    private static final long STANDALONE_HANDOFF_DELAY_MS = 240L;
    private static final long STANDALONE_PHASE1_SHIFT_MS = 180L;

    // Normalized bounding box of the red symbol inside logo_nextzen_orbit_{dark,light}.webp (378/1260 = 0.30)
    private static final float HEADER_SYMBOL_LEFT_RATIO = 0f;
    private static final float HEADER_SYMBOL_TOP_RATIO = 0f;
    private static final float HEADER_SYMBOL_WIDTH_RATIO = 0.30f;

    private static final long PHASE_1_BG_FADE_MS = 220L;

    private static final long PHASE_2_START_MS = 200L;
    private static final long PHASE_2_DURATION_MS = 250L;
    private static final long AMBIENT_GLOW_TOTAL_MS = 420L;
    private static final float ORBIT_RING_START_SCALE = 0.85f;
    private static final float ORBIT_RING_END_SCALE = 1.30f;
    private static final float LOGO_PHASE_2_SCALE = 1.08f;

    private static final long PHASE_3_START_MS = 450L;
    private static final long PHASE_3_DURATION_MS = 300L;
    private static final long CROSSFADE_START_MS = 650L;
    private static final long CROSSFADE_DURATION_MS = 100L;
    private static final long LOGO_FADEOUT_START_MS = 665L;
    private static final long LOGO_FADEOUT_DURATION_MS = 85L;

    private static final long PHASE_4_START_MS = 750L;
    private static final long PHASE_4_STAGGER_MS = 15L;
    private static final long PHASE_4_ITEM_DURATION_MS = 140L;

    private final ActivityHomeBinding binding;
    private final float revealTranslationY;
    private final Handler safetyHandler = new Handler(Looper.getMainLooper());

    @Nullable
    private AnimatorSet masterAnimator;
    @Nullable
    private ViewTreeObserver.OnGlobalLayoutListener pendingLayoutListener;
    @Nullable
    private Runnable pendingInsetsFallbackRunnable;
    @Nullable
    private Runnable standaloneHandoffRunnable;
    @Nullable
    private Runnable safetyTimeoutRunnable;
    @Nullable
    private SplashScreenViewProvider pendingSplashProvider;
    private boolean timelineStarted = false;
    private boolean completed = false;
    private boolean destroyed = false;

    public SplashAnimationController(@NonNull ActivityHomeBinding binding) {
        this.binding = binding;
        this.revealTranslationY = binding.getRoot()
                .getResources()
                .getDimension(R.dimen.splash_reveal_translation_y);
    }

    /**
     * Prepares all home content views in their hidden pre-reveal state and displays the centered
     * standalone logo overlay so there is no blank frame before handoff.
     */
    public void prepareForLaunchAnimation() {
        if (destroyed) {
            return;
        }
        completed = false;
        timelineStarted = false;

        binding.splashOverlayContainer.setVisibility(View.VISIBLE);
        binding.splashOverlayContainer.setClickable(true);
        binding.splashOverlayContainer.setFocusable(true);
        binding.splashBgScrim.setAlpha(1f);

        // Centered via layout_gravity="center" in XML so logo is immediately visible on Frame 0
        ImageView overlayLogo = binding.ivSplashAnimatedLogo;
        overlayLogo.setVisibility(View.VISIBLE);
        overlayLogo.setAlpha(1f);
        overlayLogo.setTranslationX(0f);
        overlayLogo.setTranslationY(0f);
        overlayLogo.setScaleX(1f);
        overlayLogo.setScaleY(1f);
        overlayLogo.setRotation(0f);

        binding.orbitalGlowView.setRingScale(ORBIT_RING_START_SCALE);
        binding.orbitalGlowView.setRingAlpha(0f);
        binding.orbitalGlowView.setLightAlpha(0f);
        binding.orbitalGlowView.setAmbientGlowAlpha(0f);

        // Hide header logo and home elements to prevent duplicate logos and prepare staggered reveal
        binding.includeHomeHeader.ivBrandLogo.setAlpha(0f);
        binding.includeHomeHeader.btnHeaderSignIn.setAlpha(0f);
        binding.includeHomeHeader.btnHeaderThemeToggle.setAlpha(0f);

        for (View[] group : getHeroRevealGroups(binding)) {
            for (View view : group) {
                view.setAlpha(0f);
                view.setTranslationY(revealTranslationY);
            }
        }

        scheduleSafetyTimeout("Splash handoff/transition did not complete within 2s safety timeout");
        scheduleStandaloneHandoff();
    }

    /**
     * Hands off from the system SplashScreen to the custom overlay once layout bounds are ready,
     * removes the system SplashScreen provider immediately after handoff, and starts the 950ms timeline.
     */
    public void startWithSystemSplash(@NonNull SplashScreenViewProvider splashScreenView) {
        if (destroyed || completed) {
            splashScreenView.remove();
            return;
        }
        if (timelineStarted) {
            splashScreenView.remove();
            return;
        }
        cancelStandaloneHandoff();
        pendingSplashProvider = splashScreenView;
        scheduleSafetyTimeout("Splash layout readiness or transition exceeded 2s safety timeout");
        startAnimationWhenReady(false);
    }

    private void scheduleStandaloneHandoff() {
        cancelStandaloneHandoff();
        final FrameLayout overlay = binding.splashOverlayContainer;
        standaloneHandoffRunnable = () -> {
            standaloneHandoffRunnable = null;
            if (destroyed || completed || timelineStarted || pendingSplashProvider != null) {
                return;
            }
            startAnimationWhenReady(true);
        };
        // Arm the fallback delay after the first layout/frame is posted so cold-start JIT/draw
        // time does not prematurely trigger standalone playback before OnExitAnimationListener fires.
        overlay.post(() -> {
            if (!destroyed && !completed && !timelineStarted && pendingSplashProvider == null
                    && standaloneHandoffRunnable != null) {
                safetyHandler.postDelayed(standaloneHandoffRunnable, STANDALONE_HANDOFF_DELAY_MS);
            }
        });
    }

    private void cancelStandaloneHandoff() {
        if (standaloneHandoffRunnable != null) {
            safetyHandler.removeCallbacks(standaloneHandoffRunnable);
            standaloneHandoffRunnable = null;
        }
    }

    private void startAnimationWhenReady(boolean fromStandaloneFallback) {
        FrameLayout overlay = binding.splashOverlayContainer;
        ImageView headerLogo = binding.includeHomeHeader.ivBrandLogo;

        if (isLayoutReadyForTransition(overlay, headerLogo, true)) {
            startCoordinatedTimelineSafely(fromStandaloneFallback);
        } else {
            if (ViewCompat.getRootWindowInsets(overlay) == null) {
                ViewCompat.requestApplyInsets(binding.homeRoot);
            }
            clearPendingLayoutListener();
            pendingLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (destroyed || completed || timelineStarted) {
                        clearPendingLayoutListener();
                        return;
                    }
                    if (isLayoutReadyForTransition(overlay, headerLogo, true)) {
                        clearPendingLayoutListener();
                        startCoordinatedTimelineSafely(fromStandaloneFallback);
                    }
                }
            };
            overlay.getViewTreeObserver().addOnGlobalLayoutListener(pendingLayoutListener);

            // Fallback check in case layout settled without triggering another OnGlobalLayoutListener;
            // restores immediately if animation cannot start so we never stall on the safety timeout.
            pendingInsetsFallbackRunnable = () -> {
                pendingInsetsFallbackRunnable = null;
                if (destroyed || completed || timelineStarted) {
                    return;
                }
                clearPendingLayoutListener();
                if (isLayoutReadyForTransition(overlay, headerLogo, false)) {
                    startCoordinatedTimelineSafely(fromStandaloneFallback);
                } else {
                    logDebugFailure("Layout bounds unavailable after settle; restoring home immediately", null);
                    completeSplashTransition();
                }
            };
            overlay.postDelayed(pendingInsetsFallbackRunnable, 120L);
        }
    }

    private boolean isLayoutReadyForTransition(
            @NonNull FrameLayout overlay,
            @NonNull ImageView headerLogo,
            boolean requireWindowInsets
    ) {
        boolean basicReady = overlay.getWidth() > 0
                && overlay.getHeight() > 0
                && headerLogo.getWidth() > 0
                && headerLogo.getHeight() > 0
                && headerLogo.getDrawable() != null;
        if (!basicReady) {
            return false;
        }
        return !requireWindowInsets || ViewCompat.getRootWindowInsets(overlay) != null;
    }

    private void startCoordinatedTimelineSafely(boolean fromStandaloneFallback) {
        try {
            beginCoordinatedTimeline(fromStandaloneFallback);
        } catch (RuntimeException error) {
            logDebugFailure("Unexpected failure while starting splash transition", error);
            completeSplashTransition();
        }
    }

    private void beginCoordinatedTimeline(boolean fromStandaloneFallback) {
        if (destroyed || completed || timelineStarted) {
            removeSplashProviderSafely();
            return;
        }

        FrameLayout overlay = binding.splashOverlayContainer;
        ImageView overlayLogo = binding.ivSplashAnimatedLogo;
        ImageView headerLogo = binding.includeHomeHeader.ivBrandLogo;
        Drawable headerDrawable = headerLogo.getDrawable();

        int overlayW = overlay.getWidth();
        int overlayH = overlay.getHeight();
        int logoW = overlayLogo.getWidth() > 0
                ? overlayLogo.getWidth()
                : overlay.getResources().getDimensionPixelSize(R.dimen.splash_overlay_logo_width);
        int logoH = overlayLogo.getHeight() > 0
                ? overlayLogo.getHeight()
                : overlay.getResources().getDimensionPixelSize(R.dimen.splash_overlay_logo_height);

        if (overlayW <= 0 || overlayH <= 0 || logoW <= 0 || logoH <= 0
                || headerDrawable == null || headerDrawable.getIntrinsicWidth() <= 0) {
            logDebugFailure("Required splash views or dimensions unavailable; restoring home screen", null);
            completeSplashTransition();
            return;
        }

        timelineStarted = true;
        cancelStandaloneHandoff();
        // Refresh the ~2s safety timeout from the moment the custom transition actually begins
        scheduleSafetyTimeout("Custom splash transition failed to complete within 2s safety timeout");

        // overlayLogo is centered via layout_gravity="center", so its resting translation is (0, 0)
        float startCenterX = overlayLogo.getLeft() + logoW / 2f;
        float startCenterY = overlayLogo.getTop() + logoH / 2f;

        overlayLogo.setTranslationX(0f);
        overlayLogo.setTranslationY(0f);
        overlayLogo.setPivotX(logoW / 2f);
        overlayLogo.setPivotY(logoH / 2f);
        overlayLogo.setVisibility(View.VISIBLE);

        binding.orbitalGlowView.configureGeometry(startCenterX, startCenterY, logoW);

        // Compute exact destination from measured header logo bounds, ImageMatrix, and symbol ratio
        int[] overlayLoc = new int[2];
        int[] headerLoc = new int[2];
        overlay.getLocationInWindow(overlayLoc);
        headerLogo.getLocationInWindow(headerLoc);

        RectF renderedLogoRect = new RectF(
                0f,
                0f,
                headerDrawable.getIntrinsicWidth(),
                headerDrawable.getIntrinsicHeight()
        );
        headerLogo.getImageMatrix().mapRect(renderedLogoRect);

        float fullLogoLeft = (headerLoc[0] - overlayLoc[0])
                + headerLogo.getPaddingLeft()
                + renderedLogoRect.left;
        float fullLogoTop = (headerLoc[1] - overlayLoc[1])
                + headerLogo.getPaddingTop()
                + renderedLogoRect.top;
        float fullLogoWidth = renderedLogoRect.width();
        float fullLogoHeight = renderedLogoRect.height();

        float destSymbolWidth = fullLogoWidth * HEADER_SYMBOL_WIDTH_RATIO;
        float destSymbolLeft = fullLogoLeft + fullLogoWidth * HEADER_SYMBOL_LEFT_RATIO;
        float destSymbolTop = fullLogoTop + fullLogoHeight * HEADER_SYMBOL_TOP_RATIO;
        float destCenterX = destSymbolLeft + destSymbolWidth / 2f;
        float destCenterY = destSymbolTop + fullLogoHeight / 2f;

        float destTx = destCenterX - startCenterX;
        float destTy = destCenterY - startCenterY;
        float targetScale = Math.max(0.1f, destSymbolWidth / logoW);
        long phaseShiftMs = fromStandaloneFallback ? STANDALONE_PHASE1_SHIFT_MS : 0L;
        long phase2Start = Math.max(0L, PHASE_2_START_MS - phaseShiftMs);
        long phase3Start = Math.max(0L, PHASE_3_START_MS - phaseShiftMs);
        long crossfadeStart = Math.max(0L, CROSSFADE_START_MS - phaseShiftMs);
        long logoFadeoutStart = Math.max(0L, LOGO_FADEOUT_START_MS - phaseShiftMs);
        long phase4Start = Math.max(0L, PHASE_4_START_MS - phaseShiftMs);

        // Remove the system splash provider once the custom overlay is positioned and ready to draw
        overlay.post(this::removeSplashProviderSafely);

        List<Animator> animators = new ArrayList<>();

        // Phase 1 (0-200ms): Smoothly blend solid splash scrim into root ambient gradient
        ObjectAnimator scrimFade = ObjectAnimator.ofFloat(binding.splashBgScrim, View.ALPHA, 1f, 0f);
        scrimFade.setStartDelay(0L);
        scrimFade.setDuration(PHASE_1_BG_FADE_MS);
        scrimFade.setInterpolator(new LinearInterpolator());
        animators.add(scrimFade);

        // Phase 2 (200-450ms): Tilted elliptical orbital light reveal + subtle upright logo scale
        Interpolator fastOutSlowIn = new FastOutSlowInInterpolator();
        Interpolator linear = new LinearInterpolator();

        ObjectAnimator orbitProgressAnim = ObjectAnimator.ofFloat(
                binding.orbitalGlowView, "orbitProgress", 0f, 1f);
        orbitProgressAnim.setStartDelay(phase2Start);
        orbitProgressAnim.setDuration(PHASE_2_DURATION_MS);
        orbitProgressAnim.setInterpolator(linear);
        animators.add(orbitProgressAnim);

        ObjectAnimator ringScaleAnim = ObjectAnimator.ofFloat(
                binding.orbitalGlowView, "ringScale", ORBIT_RING_START_SCALE, ORBIT_RING_END_SCALE);
        ringScaleAnim.setStartDelay(phase2Start);
        ringScaleAnim.setDuration(PHASE_2_DURATION_MS);
        ringScaleAnim.setInterpolator(fastOutSlowIn);
        animators.add(ringScaleAnim);

        PropertyValuesHolder ringAlphaPvh = PropertyValuesHolder.ofKeyframe(
                "ringAlpha",
                Keyframe.ofFloat(0f, 0f),
                Keyframe.ofFloat(0.28f, 1f),
                Keyframe.ofFloat(0.68f, 1f),
                Keyframe.ofFloat(1f, 0f)
        );
        ObjectAnimator ringAlphaAnim =
                ObjectAnimator.ofPropertyValuesHolder(binding.orbitalGlowView, ringAlphaPvh);
        ringAlphaAnim.setStartDelay(phase2Start);
        ringAlphaAnim.setDuration(PHASE_2_DURATION_MS);
        ringAlphaAnim.setInterpolator(linear);
        animators.add(ringAlphaAnim);

        PropertyValuesHolder lightAlphaPvh = PropertyValuesHolder.ofKeyframe(
                "lightAlpha",
                Keyframe.ofFloat(0f, 0f),
                Keyframe.ofFloat(0.24f, 1f),
                Keyframe.ofFloat(0.74f, 1f),
                Keyframe.ofFloat(1f, 0f)
        );
        ObjectAnimator lightAlphaAnim =
                ObjectAnimator.ofPropertyValuesHolder(binding.orbitalGlowView, lightAlphaPvh);
        lightAlphaAnim.setStartDelay(phase2Start);
        lightAlphaAnim.setDuration(PHASE_2_DURATION_MS);
        lightAlphaAnim.setInterpolator(linear);
        animators.add(lightAlphaAnim);

        PropertyValuesHolder ambientGlowPvh = PropertyValuesHolder.ofKeyframe(
                "ambientGlowAlpha",
                Keyframe.ofFloat(0f, 0f),
                Keyframe.ofFloat(0.28f, 1f),
                Keyframe.ofFloat(0.58f, 1f),
                Keyframe.ofFloat(1f, 0f)
        );
        ObjectAnimator ambientGlowAnim =
                ObjectAnimator.ofPropertyValuesHolder(binding.orbitalGlowView, ambientGlowPvh);
        ambientGlowAnim.setStartDelay(phase2Start);
        ambientGlowAnim.setDuration(AMBIENT_GLOW_TOTAL_MS);
        ambientGlowAnim.setInterpolator(linear);
        animators.add(ambientGlowAnim);

        ObjectAnimator logoScaleUpX =
                ObjectAnimator.ofFloat(overlayLogo, View.SCALE_X, 1f, LOGO_PHASE_2_SCALE);
        logoScaleUpX.setStartDelay(phase2Start);
        logoScaleUpX.setDuration(PHASE_2_DURATION_MS);
        logoScaleUpX.setInterpolator(fastOutSlowIn);
        animators.add(logoScaleUpX);

        ObjectAnimator logoScaleUpY =
                ObjectAnimator.ofFloat(overlayLogo, View.SCALE_Y, 1f, LOGO_PHASE_2_SCALE);
        logoScaleUpY.setStartDelay(phase2Start);
        logoScaleUpY.setDuration(PHASE_2_DURATION_MS);
        logoScaleUpY.setInterpolator(fastOutSlowIn);
        animators.add(logoScaleUpY);

        // Phase 3 (450-750ms): Slightly curved decelerating movement to header + crossfade (650-750ms)
        Interpolator moveBezier = PathInterpolatorCompat.create(0.22f, 1f, 0.36f, 1f);
        Path curvedPath = new Path();
        curvedPath.moveTo(0f, 0f);
        float ctrlX = destTx * 0.25f;
        float ctrlY = destTy * 0.55f;
        curvedPath.quadTo(ctrlX, ctrlY, destTx, destTy);

        ObjectAnimator logoMoveAnim =
                ObjectAnimator.ofFloat(overlayLogo, View.TRANSLATION_X, View.TRANSLATION_Y, curvedPath);
        logoMoveAnim.setStartDelay(phase3Start);
        logoMoveAnim.setDuration(PHASE_3_DURATION_MS);
        logoMoveAnim.setInterpolator(moveBezier);
        animators.add(logoMoveAnim);

        ObjectAnimator logoShrinkX =
                ObjectAnimator.ofFloat(overlayLogo, View.SCALE_X, LOGO_PHASE_2_SCALE, targetScale);
        logoShrinkX.setStartDelay(phase3Start);
        logoShrinkX.setDuration(PHASE_3_DURATION_MS);
        logoShrinkX.setInterpolator(moveBezier);
        animators.add(logoShrinkX);

        ObjectAnimator logoShrinkY =
                ObjectAnimator.ofFloat(overlayLogo, View.SCALE_Y, LOGO_PHASE_2_SCALE, targetScale);
        logoShrinkY.setStartDelay(phase3Start);
        logoShrinkY.setDuration(PHASE_3_DURATION_MS);
        logoShrinkY.setInterpolator(moveBezier);
        animators.add(logoShrinkY);

        ObjectAnimator headerLogoFadeIn =
                ObjectAnimator.ofFloat(headerLogo, View.ALPHA, 0f, 1f);
        headerLogoFadeIn.setStartDelay(crossfadeStart);
        headerLogoFadeIn.setDuration(CROSSFADE_DURATION_MS);
        headerLogoFadeIn.setInterpolator(linear);
        animators.add(headerLogoFadeIn);

        ObjectAnimator overlayLogoFadeOut =
                ObjectAnimator.ofFloat(overlayLogo, View.ALPHA, 1f, 0f);
        overlayLogoFadeOut.setStartDelay(logoFadeoutStart);
        overlayLogoFadeOut.setDuration(LOGO_FADEOUT_DURATION_MS);
        overlayLogoFadeOut.setInterpolator(linear);
        animators.add(overlayLogoFadeOut);

        // Phase 4 (750-950ms): Staggered reveal of header actions and hero section elements
        Interpolator decelerate = UiUtils.DECELERATE_INTERPOLATOR;
        long delay = phase4Start;

        animators.add(createFadeIn(binding.includeHomeHeader.btnHeaderSignIn, delay, PHASE_4_ITEM_DURATION_MS, decelerate));
        animators.add(createFadeIn(binding.includeHomeHeader.btnHeaderThemeToggle, delay, PHASE_4_ITEM_DURATION_MS, decelerate));

        for (View[] group : getHeroRevealGroups(binding)) {
            delay += PHASE_4_STAGGER_MS;
            for (View view : group) {
                animators.add(createFadeIn(view, delay, PHASE_4_ITEM_DURATION_MS, decelerate));
                animators.add(createSlideUp(view, delay, PHASE_4_ITEM_DURATION_MS, decelerate));
            }
        }

        AnimatorSet set = new AnimatorSet();
        set.playTogether(animators);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                completeSplashTransition();
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                completeSplashTransition();
            }
        });
        masterAnimator = set;
        set.start();
    }

    private ObjectAnimator createFadeIn(
            @NonNull View target,
            long startDelay,
            long duration,
            @NonNull Interpolator interpolator
    ) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(target, View.ALPHA, 0f, 1f);
        anim.setStartDelay(startDelay);
        anim.setDuration(duration);
        anim.setInterpolator(interpolator);
        return anim;
    }

    private ObjectAnimator createSlideUp(
            @NonNull View target,
            long startDelay,
            long duration,
            @NonNull Interpolator interpolator
    ) {
        ObjectAnimator anim =
                ObjectAnimator.ofFloat(target, View.TRANSLATION_Y, revealTranslationY, 0f);
        anim.setStartDelay(startDelay);
        anim.setDuration(duration);
        anim.setInterpolator(interpolator);
        return anim;
    }

    @NonNull
    private static View[][] getHeroRevealGroups(@NonNull ActivityHomeBinding binding) {
        return new View[][]{
                new View[]{binding.includeHeroSection.llAdmissionBadge},
                new View[]{
                        binding.includeHeroSection.tvHeroHeadingLine1,
                        binding.includeHeroSection.tvHeroHeadingLine2
                },
                new View[]{binding.includeHeroSection.tvHeroDescription},
                new View[]{binding.includeHeroSection.includeHeroBenefits.getRoot()},
                new View[]{binding.includeHeroSection.btnApplyToJoin},
                new View[]{binding.includeHeroSection.btnHowItWorks},
                new View[]{binding.includeHomeFooter.getRoot()}
        };
    }

    /**
     * Centralized, idempotent restoration method guaranteeing the home screen becomes visible and
     * interactive regardless of whether the splash animation completed, was skipped, or failed.
     */
    public void completeSplashTransition() {
        if (destroyed) {
            destroy();
            return;
        }
        completed = true;
        cancelStandaloneHandoff();
        cancelSafetyTimeout();
        clearPendingLayoutListener();
        cancelRunningAnimatorSafely();
        removeSplashProviderSafely();
        restoreHomeViewsImmediate(binding);
    }

    /**
     * Restores all home screen views and removes the custom splash overlay in one atomic pass.
     */
    public static void restoreHomeViewsImmediate(@NonNull ActivityHomeBinding binding) {
        binding.splashOverlayContainer.setVisibility(View.GONE);
        binding.splashOverlayContainer.setClickable(false);
        binding.splashOverlayContainer.setFocusable(false);

        ImageView overlayLogo = binding.ivSplashAnimatedLogo;
        overlayLogo.setVisibility(View.GONE);
        overlayLogo.setAlpha(0f);
        overlayLogo.setTranslationX(0f);
        overlayLogo.setTranslationY(0f);
        overlayLogo.setScaleX(1f);
        overlayLogo.setScaleY(1f);
        overlayLogo.setRotation(0f);

        binding.splashBgScrim.setAlpha(0f);
        binding.orbitalGlowView.setRingAlpha(0f);
        binding.orbitalGlowView.setLightAlpha(0f);
        binding.orbitalGlowView.setAmbientGlowAlpha(0f);

        binding.homeRoot.setVisibility(View.VISIBLE);
        binding.homeRoot.setAlpha(1f);
        binding.homeRoot.setTranslationX(0f);
        binding.homeRoot.setTranslationY(0f);
        binding.homeRoot.setScaleX(1f);
        binding.homeRoot.setScaleY(1f);
        binding.homeRoot.setEnabled(true);

        binding.nsvHomeContent.setVisibility(View.VISIBLE);
        binding.nsvHomeContent.setAlpha(1f);
        binding.nsvHomeContent.setTranslationX(0f);
        binding.nsvHomeContent.setTranslationY(0f);
        binding.nsvHomeContent.setScaleX(1f);
        binding.nsvHomeContent.setScaleY(1f);

        restoreViewRestingState(binding.includeHomeHeader.ivBrandLogo);
        restoreViewRestingState(binding.includeHomeHeader.btnHeaderSignIn);
        restoreViewRestingState(binding.includeHomeHeader.btnHeaderThemeToggle);

        for (View[] group : getHeroRevealGroups(binding)) {
            for (View view : group) {
                restoreViewRestingState(view);
            }
        }
    }

    private static void restoreViewRestingState(@NonNull View view) {
        view.setVisibility(View.VISIBLE);
        view.setAlpha(1f);
        view.setTranslationX(0f);
        view.setTranslationY(0f);
        view.setScaleX(1f);
        view.setScaleY(1f);
    }

    private void scheduleSafetyTimeout(@NonNull String timeoutReason) {
        cancelSafetyTimeout();
        safetyTimeoutRunnable = () -> {
            safetyTimeoutRunnable = null;
            if (destroyed || completed) {
                return;
            }
            logDebugFailure(timeoutReason, null);
            completeSplashTransition();
        };
        safetyHandler.postDelayed(safetyTimeoutRunnable, SPLASH_SAFETY_TIMEOUT_MS);
    }

    private void cancelSafetyTimeout() {
        if (safetyTimeoutRunnable != null) {
            safetyHandler.removeCallbacks(safetyTimeoutRunnable);
            safetyTimeoutRunnable = null;
        }
    }

    private void cancelRunningAnimatorSafely() {
        if (masterAnimator != null) {
            AnimatorSet animatorToCancel = masterAnimator;
            masterAnimator = null;
            animatorToCancel.removeAllListeners();
            animatorToCancel.cancel();
        }
    }

    private void removeSplashProviderSafely() {
        if (pendingSplashProvider != null) {
            try {
                pendingSplashProvider.remove();
            } catch (RuntimeException error) {
                logDebugFailure("Failed to remove SplashScreenViewProvider cleanly", error);
            }
            pendingSplashProvider = null;
        }
    }

    private void clearPendingLayoutListener() {
        if (pendingInsetsFallbackRunnable != null) {
            binding.splashOverlayContainer.removeCallbacks(pendingInsetsFallbackRunnable);
            pendingInsetsFallbackRunnable = null;
        }
        if (pendingLayoutListener != null) {
            ViewTreeObserver vto = binding.splashOverlayContainer.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.removeOnGlobalLayoutListener(pendingLayoutListener);
            }
            pendingLayoutListener = null;
        }
    }

    private void logDebugFailure(@NonNull String message, @Nullable Throwable error) {
        if (isDebuggable()) {
            if (error != null) {
                Log.w(TAG, message, error);
            } else {
                Log.w(TAG, message);
            }
        }
    }

    private boolean isDebuggable() {
        return (binding.getRoot().getContext().getApplicationInfo().flags
                & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
    }

    /**
     * Releases all animation resources and listeners when the hosting Activity is destroyed without
     * mutating views that are being torn down.
     */
    public void destroy() {
        destroyed = true;
        cancelStandaloneHandoff();
        cancelSafetyTimeout();
        clearPendingLayoutListener();
        cancelRunningAnimatorSafely();
        removeSplashProviderSafely();
    }
}
