package com.queuems.model;

/**
 * Permitted lifecycle states for a Queue Token.
 */
public enum TokenStatus {
    WAITING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    public static boolean isValid(String statusStr) {
        if (statusStr == null) return false;
        for (TokenStatus status : values()) {
            if (status.name().equalsIgnoreCase(statusStr.trim())) {
                return true;
            }
        }
        return false;
    }

    public static TokenStatus fromString(String statusStr) {
        if (statusStr == null) return null;
        for (TokenStatus status : values()) {
            if (status.name().equalsIgnoreCase(statusStr.trim())) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown token status: " + statusStr);
    }
}
