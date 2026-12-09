package messages;

import messages.message_attributes.RejectReason;

public record ConnectionResult(boolean accepted, RejectReason rejectReason, String message){}

