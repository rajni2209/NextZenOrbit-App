package com.nextzenorbit.app.feature.dashboard.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentJobSearchResultsBinding;

/**
 * Temporary destination screen displaying the Job Search Results heading.
 * Content area is kept empty for future design and backend integration phase.
 */
public class JobSearchResultsFragment extends Fragment {

    @Nullable
    private FragmentJobSearchResultsBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentJobSearchResultsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llJobSearchResultsIntro;
        final View contentView = binding.flJobSearchResultsContent;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llJobSearchResultsRoot, (v, windowInsets) -> {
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
                    baseStart + sysInsets.left,
                    UiUtils.dpToPxInt(requireContext(), 8),
                    baseEnd + sysInsets.right,
                    sysInsets.bottom + UiUtils.dpToPxInt(requireContext(), 16)
            );
            return windowInsets;
        });

        binding.llJobSearchResultsRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llJobSearchResultsRoot);
            }
        });
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
