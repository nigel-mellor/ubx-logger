package com.ubx;

/**
 * Represents a generic UBX-NAV message.
 * Class 0x01.
 */
public record Nav(
    int msgClass,
    int msgId,
    byte[] payload
) {
    public static final int MSG_CLASS = 0x01;

    /**
     * "Parses" a generic NAV message.
     * Performs basic validation on class and payload existence.
     */
    public static Nav parse(final int msgClass, final int msgId, final byte[] payload) {
        if (msgClass != MSG_CLASS) {
            throw new IllegalArgumentException("Invalid message class for NAV: 0x" + Integer.toHexString(msgClass));
        }
        if (payload == null) {
            throw new IllegalArgumentException("Payload cannot be null");
        }
        // Specific payload structure is unknown, so length-specific checks are limited
        // to ensuring the payload matches what the parser delivered.
        return new Nav(msgClass, msgId, payload);
    }

    @Override
    public String toString() {
        return String.format(
            "NAV: Class 0x%02X, ID 0x%02X, Length %d",
            msgClass, msgId, payload.length
        );
    }
}
