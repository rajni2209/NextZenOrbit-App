package com.nextzenorbit.app.feature.dashboard.model;

import androidx.annotation.NonNull;

/**
 * Model representing a message entry in the conversation history,
 * which can be a date separator, an incoming message, or an outgoing message.
 */
public class MessageItem {

    public enum Type {
        DATE_SEPARATOR,
        INCOMING,
        OUTGOING
    }

    @NonNull
    private final Type type;
    @NonNull
    private final String content;
    @NonNull
    private final String timestamp;

    public MessageItem(@NonNull Type type, @NonNull String content, @NonNull String timestamp) {
        this.type = type;
        this.content = content;
        this.timestamp = timestamp;
    }

    public static MessageItem createDateSeparator(@NonNull String dateText) {
        return new MessageItem(Type.DATE_SEPARATOR, dateText, "");
    }

    public static MessageItem createOutgoing(@NonNull String text, @NonNull String time) {
        return new MessageItem(Type.OUTGOING, text, time);
    }

    public static MessageItem createIncoming(@NonNull String text, @NonNull String time) {
        return new MessageItem(Type.INCOMING, text, time);
    }

    @NonNull
    public Type getType() {
        return type;
    }

    @NonNull
    public String getContent() {
        return content;
    }

    @NonNull
    public String getTimestamp() {
        return timestamp;
    }
}
