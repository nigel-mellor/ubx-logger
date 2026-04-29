package com.ubx;

/**
 * Represents a UBX-NAV message.
 * Class 0x01.
 */
public sealed interface INavMessage permits NavPvtMessage, GenericNavMessage {
    int MSG_CLASS = 0x01;

    int msgClass();
    int msgId();
    byte[] payload();

    /**
     * Factory method to create a generic NAV message for unhandled types.
     */
    static INavMessage parse(final int msgClass, final int msgId, final byte[] payload) {
        if (msgClass != MSG_CLASS) {
            throw new IllegalArgumentException("Invalid message class for NAV: 0x" + Integer.toHexString(msgClass));
        }
        if (payload == null) {
            throw new IllegalArgumentException("Payload cannot be null");
        }
        return new GenericNavMessage(msgClass, msgId, payload);
    }
}
