package com.ubx;

/**
 * Represents UBX-NAV messages that don't have a specialized record.
 */
public record GenericNavMessage(
    int msgClass,
    int msgId,
    byte[] payload
) implements INavMessage {
    @Override
    public String toString() {
        return String.format(
            "NAV: Class 0x%02X, ID 0x%02X, Length %d",
            msgClass, msgId, payload.length
        );
    }
}
