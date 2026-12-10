package dev.evicuo.protocol.messages.message_attributes;

public enum RejectReason {
    BAD_TOKEN,
    OUTDATED_VERSION,
    ALREADY_CONNECTED,
    LINE_BUSY,
    NOT_APPLICABLE;
}
