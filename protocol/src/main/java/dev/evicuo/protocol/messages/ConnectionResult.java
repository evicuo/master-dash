package dev.evicuo.protocol.messages;

import dev.evicuo.protocol.messages.message_attributes.RejectReason;

/**
 * Message that is only sent from the server (panel) to the client
 * Sent only after an Establish Connection message has been sent
 *
 * @param accepted Whether the establish connection request is rejected/accepted
 * @param rejectReason Reason for rejection, enum
 * @param message Human-readable reason for rejection
 */
public record ConnectionResult(boolean accepted, RejectReason rejectReason, String message){}

