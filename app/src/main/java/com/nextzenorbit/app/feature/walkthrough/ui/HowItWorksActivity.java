package com.nextzenorbit.app.feature.walkthrough.ui;

import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.ThemeManager;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.ActivityHowItWorksBinding;
import com.nextzenorbit.app.feature.auth.ui.SignUpActivity;
import com.nextzenorbit.app.feature.walkthrough.viewmodel.WalkthroughViewModel;

/**
 * Full-screen "How It Works" walkthrough Activity presenting NextZen Orbit capabilities
 * with a fixed branded header, scrollable page content, horizontal page transitions, and
 * fixed footer controls with animated pagination dots.
 */
public class HowItWorksActivity extends AppCompatActivity {

    private ActivityHowItWorksBinding binding;
    private WalkthroughViewModel viewModel;
    private WalkthroughFooter footerController;
    private boolean isNavigationLocked = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.applySavedTheme(this);
        super.onCreate(savedInstanceState);

        binding = ActivityHowItWorksBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiUtils.configureEdgeToEdge(this, binding.getRoot());

        applyWindowInsets();
        setupWalkthroughComponents();
        setupBackNavigation();
        observeUiState();
    }

    private void applyWindowInsets() {
        final View headerView = binding.includeWalkthroughHeader.walkthroughHeaderContainer;
        final int headerStart = headerView.getPaddingStart();
        final int headerTop = headerView.getPaddingTop();
        final int headerEnd = headerView.getPaddingEnd();
        final int headerBottom = headerView.getPaddingBottom();

        final View contentView = binding.walkthroughContent;
        final int contentStart = contentView.getPaddingStart();
        final int contentTop = contentView.getPaddingTop();
        final int contentEnd = contentView.getPaddingEnd();
        final int contentBottom = contentView.getPaddingBottom();

        final View footerBar = binding.includeWalkthroughFooter.walkthroughFooterBar;
        final int footerStart = footerBar.getPaddingStart();
        final int footerTop = footerBar.getPaddingTop();
        final int footerEnd = footerBar.getPaddingEnd();
        final int footerBottom = footerBar.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(binding.walkthroughRoot, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            headerView.setPaddingRelative(
                    headerStart + insets.left,
                    headerTop + insets.top,
                    headerEnd + insets.right,
                    headerBottom
            );

            contentView.setPaddingRelative(
                    contentStart + insets.left,
                    contentTop,
                    contentEnd + insets.right,
                    contentBottom
            );

            footerBar.setPaddingRelative(
                    footerStart + insets.left,
                    footerTop,
                    footerEnd + insets.right,
                    footerBottom + insets.bottom
            );

            return windowInsets;
        });
    }

    private void setupWalkthroughComponents() {
        viewModel = new ViewModelProvider(this).get(WalkthroughViewModel.class);

        footerController = new WalkthroughFooter(
                binding.includeWalkthroughFooter,
                viewModel::onPreviousClicked,
                viewModel::onNextClicked,
                this::onApplyClicked
        );

        binding.walkthroughContent.setTransitionListener(
                inProgress -> viewModel.setTransitionInProgress(inProgress)
        );
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                closeWalkthrough();
            }
        });
    }

    private void observeUiState() {
        viewModel.getUiState().observe(this, state -> {
            if (state == null || binding == null) {
                return;
            }
            footerController.render(state);
            binding.walkthroughContent.renderPage(
                    state.getCurrentPage(),
                    state.getTransitionDirection()
            );
        });
    }

    private void onApplyClicked() {
        if (isNavigationLocked) {
            return;
        }
        isNavigationLocked = true;
        SignUpActivity.start(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        isNavigationLocked = false;
    }

    @SuppressWarnings("deprecation")
    private void closeWalkthrough() {
        finish();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                    OVERRIDE_TRANSITION_CLOSE,
                    R.anim.walkthrough_hold,
                    R.anim.walkthrough_exit
            );
        } else {
            overridePendingTransition(R.anim.walkthrough_hold, R.anim.walkthrough_exit);
        }
    }

    @Override
    protected void onDestroy() {
        if (binding != null) {
            binding.walkthroughContent.setTransitionListener(null);
            binding = null;
        }
        super.onDestroy();
    }
}
