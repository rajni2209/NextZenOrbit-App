package com.nextzenorbit.app.feature.dashboard.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentCoverLetterBinding;
import com.nextzenorbit.app.feature.application.ui.BottomSheetSelectionDialog;

import java.util.Arrays;
import java.util.List;

/**
 * Cover Letter Generator screen offering resume selection, single-line company/role inputs,
 * multiline job description with dynamic character counter, and a hidden response container
 * ready for future AI generation integration.
 */
public class CoverLetterFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;
    private static final int MIN_CHAR_THRESHOLD = 50;

    private static final List<String> DEMO_RESUME_OPTIONS = Arrays.asList(
            "Michael Benedict Rentapalli's Resume",
            "Anirudh Parupalli's Resume",
            "Untitled Resume"
    );

    @Nullable
    private FragmentCoverLetterBinding binding;
    @Nullable
    private String selectedResume;
    private boolean isGenerating = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentCoverLetterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupResumeSelector();
        setupJobDescriptionWatcher();
        setupGenerateButton();
        updateCharCounter(0);
    }

    /**
     * Smoothly scrolls the cover letter generator content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvCoverLetterContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llCoverLetterIntro;
        final View contentView = binding.llCoverLetterContent;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        binding.llCoverLetterFormCard.setClipToOutline(true);

        ViewCompat.setOnApplyWindowInsetsListener(binding.llCoverLetterRoot, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            introView.setPaddingRelative(
                    baseStart + sysInsets.left,
                    UiUtils.dpToPxInt(requireContext(), 12),
                    baseEnd + sysInsets.right,
                    UiUtils.dpToPxInt(requireContext(), 8)
            );
            contentView.setPaddingRelative(
                    contentView.getPaddingStart(),
                    contentView.getPaddingTop(),
                    contentView.getPaddingEnd(),
                    sysInsets.bottom + UiUtils.dpToPxInt(requireContext(), 16)
            );
            return windowInsets;
        });

        binding.llCoverLetterRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llCoverLetterRoot);
            }
        });
    }

    private void setupResumeSelector() {
        if (binding == null) {
            return;
        }
        UiUtils.attachPressScaleFeedback(binding.flSelectResume, PRESS_SCALE);
        binding.flSelectResume.setOnClickListener(v -> {
            Context context = getContext();
            if (context == null || binding == null) {
                return;
            }
            BottomSheetSelectionDialog.show(
                    context,
                    getString(R.string.cover_letter_label_select_resume),
                    DEMO_RESUME_OPTIONS,
                    selectedResume,
                    (index, value) -> {
                        if (binding == null) {
                            return;
                        }
                        selectedResume = value;
                        binding.tvSelectedResume.setText(value);
                        binding.tvSelectedResume.setTextColor(
                                ContextCompat.getColor(context, R.color.home_text_primary)
                        );
                    },
                    null
            );
        });
    }

    private void setupJobDescriptionWatcher() {
        if (binding == null) {
            return;
        }
        binding.etJobDescription.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Unused
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Unused
            }

            @Override
            public void afterTextChanged(Editable s) {
                int length = s != null ? s.length() : 0;
                updateCharCounter(length);
            }
        });
    }

    private void updateCharCounter(int count) {
        if (binding == null) {
            return;
        }
        binding.tvCharCounter.setText(getString(R.string.cover_letter_char_counter_fmt, count));
    }

    private void setupGenerateButton() {
        if (binding == null) {
            return;
        }
        UiUtils.attachPressScaleFeedback(binding.btnGenerateCoverLetter, PRESS_SCALE);
        binding.btnGenerateCoverLetter.setOnClickListener(v -> {
            if (isGenerating) {
                return;
            }
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).openGeneratedCoverLetterScreen();
            }
        });
    }

    /**
     * Toggles the button visual state for future generation integration.
     */
    public void setGeneratingState(boolean generating) {
        if (binding == null) {
            return;
        }
        this.isGenerating = generating;
        binding.btnGenerateCoverLetter.setEnabled(!generating);
        binding.pbGenerating.setVisibility(generating ? View.VISIBLE : View.GONE);
        binding.ivBtnSparkle.setVisibility(generating ? View.GONE : View.VISIBLE);
        binding.tvBtnGenerate.setText(
                generating
                        ? R.string.cover_letter_btn_generating
                        : R.string.cover_letter_btn_generate
        );
    }

    /**
     * Reveals the generated result container with a smooth fade-in + upward reveal animation,
     * scrolling down to the result view. (Used during future backend integration).
     */
    public void showGeneratedResult(@NonNull String resultText) {
        if (binding == null) {
            return;
        }
        binding.tvGeneratedCoverLetterContent.setText(resultText);
        View resultContainer = binding.llGeneratedResultContainer;

        if (resultContainer.getVisibility() == View.VISIBLE) {
            return;
        }

        resultContainer.setVisibility(View.VISIBLE);

        if (UiUtils.areAnimationsEnabled(requireContext())) {
            float offsetPx = 8f * getResources().getDisplayMetrics().density;
            resultContainer.setAlpha(0f);
            resultContainer.setTranslationY(offsetPx);

            AnimatorSet set = new AnimatorSet();
            set.playTogether(
                    ObjectAnimator.ofFloat(resultContainer, View.ALPHA, 0f, 1f),
                    ObjectAnimator.ofFloat(resultContainer, View.TRANSLATION_Y, offsetPx, 0f)
            );
            set.setDuration(240L);
            set.setInterpolator(UiUtils.DECELERATE_INTERPOLATOR);
            set.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (binding != null) {
                        binding.nsvCoverLetterContent.smoothScrollTo(0, resultContainer.getTop());
                    }
                }
            });
            set.start();
        } else {
            binding.nsvCoverLetterContent.smoothScrollTo(0, resultContainer.getTop());
        }
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
