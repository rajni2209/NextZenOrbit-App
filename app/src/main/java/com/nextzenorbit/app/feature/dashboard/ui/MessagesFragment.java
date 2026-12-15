package com.nextzenorbit.app.feature.dashboard.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentMessagesBinding;
import com.nextzenorbit.app.feature.dashboard.model.MessageItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Messages Fragment displaying the Your Orbit Team header, conversation history with date separators,
 * and a message composer supporting local outgoing message appending.
 */
public class MessagesFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;

    @Nullable
    private FragmentMessagesBinding binding;
    @Nullable
    private MessagesAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentMessagesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        applyWindowInsets();
        setupRecyclerView();
        setupComposer();
    }

    /**
     * Smoothly scrolls the conversation history to the latest message.
     */
    public void scrollToBottom() {
        if (binding != null && adapter != null && adapter.getItemCount() > 0) {
            binding.rvMessagesHistory.smoothScrollToPosition(adapter.getItemCount() - 1);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llMessagesIntro;
        final View composerRoot = binding.includeMessageComposer.llMessageComposerRoot;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llMessagesRoot, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime()
            );
            introView.setPaddingRelative(
                    baseStart + sysInsets.left,
                    UiUtils.dpToPxInt(requireContext(), 12),
                    baseEnd + sysInsets.right,
                    UiUtils.dpToPxInt(requireContext(), 8)
            );
            composerRoot.setPaddingRelative(
                    composerRoot.getPaddingStart(),
                    composerRoot.getPaddingTop(),
                    composerRoot.getPaddingEnd(),
                    sysInsets.bottom + UiUtils.dpToPxInt(requireContext(), 8)
            );
            return windowInsets;
        });

        binding.llMessagesRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llMessagesRoot);
            }
        });
    }

    private void setupRecyclerView() {
        if (binding == null) {
            return;
        }
        RecyclerView rv = binding.rvMessagesHistory;
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setStackFromEnd(true);
        rv.setLayoutManager(layoutManager);

        adapter = new MessagesAdapter();
        rv.setAdapter(adapter);

        List<MessageItem> initialMessages = new ArrayList<>();
        initialMessages.add(MessageItem.createDateSeparator("MON, OCT 26"));
        initialMessages.add(MessageItem.createOutgoing("Live test message from Claude (please ignore).", "1:12 AM"));
        initialMessages.add(MessageItem.createDateSeparator("YESTERDAY"));
        initialMessages.add(MessageItem.createOutgoing("hii", "11:23 PM"));

        adapter.setMessages(initialMessages);
        if (adapter.getItemCount() > 0) {
            rv.scrollToPosition(adapter.getItemCount() - 1);
        }
    }

    private void setupComposer() {
        if (binding == null) {
            return;
        }
        final EditText etInput = binding.includeMessageComposer.etMessageInput;
        final View btnSend = binding.includeMessageComposer.btnSendMessage;

        UiUtils.attachPressScaleFeedback(btnSend, PRESS_SCALE);

        etInput.addTextChangedListener(new TextWatcher() {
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
                boolean hasContent = s != null && s.toString().trim().length() > 0;
                btnSend.setEnabled(hasContent);
                btnSend.setClickable(hasContent);
                btnSend.setFocusable(hasContent);
                btnSend.setAlpha(hasContent ? 1.0f : 0.4f);
            }
        });

        btnSend.setOnClickListener(v -> {
            String text = etInput.getText() != null ? etInput.getText().toString().trim() : "";
            if (text.isEmpty() || adapter == null || binding == null) {
                return;
            }

            String timeStr = new SimpleDateFormat("h:mm a", Locale.US).format(new Date());
            adapter.addMessage(MessageItem.createOutgoing(text, timeStr));
            etInput.setText("");

            binding.rvMessagesHistory.post(() -> {
                if (binding != null && adapter != null && adapter.getItemCount() > 0) {
                    binding.rvMessagesHistory.smoothScrollToPosition(adapter.getItemCount() - 1);
                }
            });
        });
    }

    @Override
    public void onDestroyView() {
        binding = null;
        adapter = null;
        super.onDestroyView();
    }
}
