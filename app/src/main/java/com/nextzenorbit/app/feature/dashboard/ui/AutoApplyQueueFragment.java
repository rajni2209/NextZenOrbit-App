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
import com.nextzenorbit.app.databinding.FragmentAutoApplyQueueBinding;

/**
 * Temporary destination screen displaying the Auto-Apply Queue heading.
 * Content area is kept empty for future design and backend integration phase.
 */
public class AutoApplyQueueFragment extends Fragment {

    @Nullable
    private FragmentAutoApplyQueueBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentAutoApplyQueueBinding.inflate(inflater, container, false);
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
        final View introView = binding.llAutoApplyQueueIntro;
        final View contentView = binding.flAutoApplyQueueContent;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llAutoApplyQueueRoot, (v, windowInsets) -> {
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

        binding.llAutoApplyQueueRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llAutoApplyQueueRoot);
            }
        });
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
