package com.nextzenorbit.app.feature.dashboard.ui;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentMyResumesBinding;

/**
 * My Resumes Fragment displaying the page introduction, an interactive dashed upload box,
 * and native document picker integration for PDF and Word documents.
 */
public class MyResumesFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;

    @Nullable
    private FragmentMyResumesBinding binding;

    private final ActivityResultLauncher<String[]> documentPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    onDocumentSelected(uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentMyResumesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupUploadBox();
    }

    /**
     * Smoothly scrolls the my resumes content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvMyResumesContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llMyResumesIntro;
        final View contentView = binding.llMyResumesScrollContent;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llMyResumesRoot, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime()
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
                    sysInsets.bottom + UiUtils.dpToPxInt(requireContext(), 24)
            );
            return windowInsets;
        });

        binding.llMyResumesRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llMyResumesRoot);
            }
        });
    }

    private void setupUploadBox() {
        if (binding == null) {
            return;
        }
        View uploadBox = binding.includeUploadResumeBox.flUploadResumeBox;
        UiUtils.attachPressScaleFeedback(uploadBox, PRESS_SCALE);
        uploadBox.setOnClickListener(v -> openDocumentPicker());
    }

    private void openDocumentPicker() {
        String[] mimeTypes = {
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        };
        try {
            documentPickerLauncher.launch(mimeTypes);
        } catch (Exception ignored) {
            // Ignore if picker fail
        }
    }

    private void onDocumentSelected(@NonNull Uri uri) {
        if (binding == null) {
            return;
        }
        String fileName = getFileName(uri);
        if (fileName == null) {
            fileName = "document.pdf";
        }
        String message = getString(R.string.my_resumes_file_selected_fmt, fileName);
        Snackbar.make(binding.llMyResumesRoot, message, Snackbar.LENGTH_SHORT).show();
    }

    @Nullable
    private String getFileName(@NonNull Uri uri) {
        Context context = getContext();
        if (context == null) {
            return null;
        }
        String result = null;
        if ("content".equals(uri.getScheme())) {
            try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index >= 0) {
                        result = cursor.getString(index);
                    }
                }
            } catch (Exception ignored) {
                // Ignore
            }
        }
        if (result == null) {
            result = uri.getPath();
            if (result != null) {
                int cut = result.lastIndexOf('/');
                if (cut != -1) {
                    result = result.substring(cut + 1);
                }
            }
        }
        return result;
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
