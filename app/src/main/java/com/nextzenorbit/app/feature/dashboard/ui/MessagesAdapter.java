package com.nextzenorbit.app.feature.dashboard.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.feature.dashboard.model.MessageItem;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter supporting Date Separator, Incoming Message, and Outgoing Message view types.
 */
public class MessagesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_DATE_SEPARATOR = 0;
    private static final int TYPE_INCOMING = 1;
    private static final int TYPE_OUTGOING = 2;

    private final List<MessageItem> messages = new ArrayList<>();

    public void setMessages(@NonNull List<MessageItem> items) {
        messages.clear();
        messages.addAll(items);
        notifyDataSetChanged();
    }

    public void addMessage(@NonNull MessageItem item) {
        messages.add(item);
        notifyItemInserted(messages.size() - 1);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    @Override
    public int getItemViewType(int position) {
        MessageItem.Type type = messages.get(position).getType();
        switch (type) {
            case DATE_SEPARATOR:
                return TYPE_DATE_SEPARATOR;
            case INCOMING:
                return TYPE_INCOMING;
            case OUTGOING:
            default:
                return TYPE_OUTGOING;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_DATE_SEPARATOR) {
            View view = inflater.inflate(R.layout.item_message_date_separator, parent, false);
            return new DateSeparatorViewHolder(view);
        } else if (viewType == TYPE_INCOMING) {
            View view = inflater.inflate(R.layout.item_message_incoming, parent, false);
            return new IncomingMessageViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_message_outgoing, parent, false);
            return new OutgoingMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MessageItem item = messages.get(position);
        if (holder instanceof DateSeparatorViewHolder) {
            ((DateSeparatorViewHolder) holder).tvDate.setText(item.getContent());
        } else if (holder instanceof IncomingMessageViewHolder) {
            ((IncomingMessageViewHolder) holder).tvText.setText(item.getContent());
            ((IncomingMessageViewHolder) holder).tvTime.setText(item.getTimestamp());
        } else if (holder instanceof OutgoingMessageViewHolder) {
            ((OutgoingMessageViewHolder) holder).tvText.setText(item.getContent());
            ((OutgoingMessageViewHolder) holder).tvTime.setText(item.getTimestamp());
        }
    }

    static class DateSeparatorViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDate;

        DateSeparatorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tv_date_separator);
        }
    }

    static class IncomingMessageViewHolder extends RecyclerView.ViewHolder {
        final TextView tvText;
        final TextView tvTime;

        IncomingMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tv_incoming_text);
            tvTime = itemView.findViewById(R.id.tv_incoming_time);
        }
    }

    static class OutgoingMessageViewHolder extends RecyclerView.ViewHolder {
        final TextView tvText;
        final TextView tvTime;

        OutgoingMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tv_outgoing_text);
            tvTime = itemView.findViewById(R.id.tv_outgoing_time);
        }
    }
}
