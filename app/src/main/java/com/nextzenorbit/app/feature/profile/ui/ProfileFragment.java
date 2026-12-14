package com.nextzenorbit.app.feature.profile.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ComponentProfileContactRowBinding;
import com.nextzenorbit.app.databinding.ComponentProfilePreferenceRowBinding;
import com.nextzenorbit.app.databinding.FragmentProfileBinding;

/**
 * Read-only candidate Profile screen displaying centered identity details, summary chips,
 * Contact &amp; Location values, and Job Preferences key-value rows.
 */
public class ProfileFragment extends Fragment {

    /**
     * Callback host for UI-only placeholder actions on the Profile screen.
     */
    public interface OnProfileActionListener {
        void onChangePhotoPlaceholderClicked();

        void onEditProfilePlaceholderClicked();
    }

    private static final long ENTRANCE_DURATION_MS = 220L;
    private static final float BUTTON_PRESS_SCALE = 0.94f;

    @Nullable
    private FragmentProfileBinding binding;
    @Nullable
    private OnProfileActionListener actionListener;
    @Nullable
    private AnimatorSet entranceAnimator;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnProfileActionListener) {
            actionListener = (OnProfileActionListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupAvatar();
        setupActions();
        setupContactRows();
        setupPreferenceRows();
    }

    /**
     * Smoothly scrolls the profile content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvProfileContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View contentView = binding.llProfileContent;
        final int baseStart = contentView.getPaddingStart();
        final int baseTop = contentView.getPaddingTop();
        final int baseEnd = contentView.getPaddingEnd();
        final int baseBottom = contentView.getPaddingBottom();
        final View backdropView = binding.viewProfileOrbitalBackdrop;

        ViewCompat.setOnApplyWindowInsetsListener(binding.nsvProfileContent, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            contentView.setPaddingRelative(
                    baseStart + sysInsets.left,
                    baseTop + sysInsets.top,
                    baseEnd + sysInsets.right,
                    baseBottom
            );
            backdropView.setTranslationY(sysInsets.top);
            return windowInsets;
        });

        binding.nsvProfileContent.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.nsvProfileContent);
            }
        });
    }

    private void setupAvatar() {
        if (binding == null) {
            return;
        }
        binding.flProfileAvatarClip.setClipToOutline(true);
        bindAvatarPhoto(R.drawable.img_profile_placeholder);
    }

    private void bindAvatarPhoto(@DrawableRes int photoRes) {
        if (binding == null) {
            return;
        }
        boolean hasPhoto = photoRes != 0
                && ContextCompat.getDrawable(requireContext(), photoRes) != null;
        if (hasPhoto) {
            binding.ivProfilePhoto.setImageResource(photoRes);
            binding.ivProfilePhoto.setVisibility(View.VISIBLE);
            binding.tvProfileAvatarInitials.setVisibility(View.GONE);
        } else {
            binding.ivProfilePhoto.setImageDrawable(null);
            binding.ivProfilePhoto.setVisibility(View.GONE);
            binding.tvProfileAvatarInitials.setVisibility(View.VISIBLE);
        }
    }

    private void setupActions() {
        if (binding == null) {
            return;
        }
        UiUtils.attachPressScaleFeedback(binding.btnProfileCamera, BUTTON_PRESS_SCALE);
        binding.btnProfileCamera.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onChangePhotoPlaceholderClicked();
            }
        });

        UiUtils.attachPressScaleFeedback(binding.btnProfileEdit, BUTTON_PRESS_SCALE);
        binding.btnProfileEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onEditProfilePlaceholderClicked();
            }
        });
    }

    private void setupContactRows() {
        if (binding == null) {
            return;
        }
        bindContactRow(
                binding.includeContactPhone,
                R.drawable.ic_profile_phone,
                R.string.profile_demo_phone
        );
        bindContactRow(
                binding.includeContactLocation,
                R.drawable.ic_profile_location,
                R.string.profile_demo_city
        );
        bindContactRow(
                binding.includeContactLinkedin,
                R.drawable.ic_profile_linkedin,
                R.string.profile_demo_linkedin
        );
    }

    private void bindContactRow(
            @NonNull ComponentProfileContactRowBinding rowBinding,
            @DrawableRes int iconRes,
            @StringRes int valueRes
    ) {
        rowBinding.ivContactIcon.setImageResource(iconRes);
        rowBinding.tvContactValue.setText(valueRes);
    }

    private void setupPreferenceRows() {
        if (binding == null) {
            return;
        }
        bindPreferenceRow(
                binding.includePrefRole,
                R.drawable.ic_profile_target,
                R.string.profile_pref_label_role,
                R.string.profile_pref_value_role,
                false
        );
        bindPreferenceRow(
                binding.includePrefLocation,
                R.drawable.ic_profile_location,
                R.string.profile_pref_label_location,
                R.string.profile_pref_value_location,
                false
        );
        bindPreferenceRow(
                binding.includePrefSalary,
                R.drawable.ic_profile_rupee,
                R.string.profile_pref_label_salary,
                R.string.profile_pref_value_salary,
                false
        );
        bindPreferenceRow(
                binding.includePrefExperience,
                R.drawable.ic_profile_experience,
                R.string.profile_pref_label_experience,
                R.string.profile_pref_value_experience,
                false
        );
        bindPreferenceRow(
                binding.includePrefWorkType,
                R.drawable.ic_layers_outline,
                R.string.profile_pref_label_work_type,
                R.string.profile_pref_value_work_type,
                true
        );
        bindPreferenceRow(
                binding.includePrefPortals,
                R.drawable.ic_profile_laptop,
                R.string.profile_pref_label_portals,
                R.string.profile_pref_value_portals,
                false
        );
    }

    private void bindPreferenceRow(
            @NonNull ComponentProfilePreferenceRowBinding rowBinding,
            @DrawableRes int iconRes,
            @StringRes int labelRes,
            @StringRes int valueRes,
            boolean displayAsPill
    ) {
        rowBinding.ivPrefIcon.setImageResource(iconRes);
        rowBinding.tvPrefLabel.setText(labelRes);
        if (displayAsPill) {
            rowBinding.tvPrefValue.setVisibility(View.GONE);
            rowBinding.tvPrefValuePill.setVisibility(View.VISIBLE);
            rowBinding.tvPrefValuePill.setText(valueRes);
        } else {
            rowBinding.tvPrefValue.setVisibility(View.VISIBLE);
            rowBinding.tvPrefValuePill.setVisibility(View.GONE);
            rowBinding.tvPrefValue.setText(valueRes);
        }
    }

    @Override
    public void onDetach() {
        actionListener = null;
        super.onDetach();
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
