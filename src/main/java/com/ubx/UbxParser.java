package com.ubx;

import java.util.function.Consumer;

/**
 * State machine for parsing UBX protocol frames.
 */
public class UbxParser {
    private enum State {
        SYNC1, SYNC2, CLASS, ID, LEN_LSB, LEN_MSB, PAYLOAD, CK_A, CK_B
    }

    private State state = State.SYNC1;
    private int msgClass;
    private int msgId;
    private int length;
    private byte[] payload;
    private int payloadIndex;
    private int ckA, ckB;

    private final Consumer<UbxMessage> callback;

    public record UbxMessage(int msgClass, int msgId, byte[] payload) {}

    public UbxParser(final Consumer<UbxMessage> callback) {
        this.callback = callback;
    }

    public void processByte(int b) {
        b &= 0xFF;

        switch (state) {
            case SYNC1:
                if (b == 0xB5) {
                    state = State.SYNC2;
                }
                break;
            case SYNC2:
                if (b == 0x62) {
                    state = State.CLASS;
                } else {
                    state = State.SYNC1;
                }
                break;
            case CLASS:
                msgClass = b;
                ckA = ckB = 0;
                updateChecksum(b);
                state = State.ID;
                break;
            case ID:
                msgId = b;
                updateChecksum(b);
                state = State.LEN_LSB;
                break;
            case LEN_LSB:
                length = b;
                updateChecksum(b);
                state = State.LEN_MSB;
                break;
            case LEN_MSB:
                length |= (b << 8);
                updateChecksum(b);
                if (length == 0) {
                    state = State.CK_A;
                } else {
                    payload = new byte[length];
                    payloadIndex = 0;
                    state = State.PAYLOAD;
                }
                break;
            case PAYLOAD:
                payload[payloadIndex++] = (byte) b;
                updateChecksum(b);
                if (payloadIndex == length) {
                    state = State.CK_A;
                }
                break;
            case CK_A:
                if (b == (ckA & 0xFF)) {
                    state = State.CK_B;
                } else {
                    state = State.SYNC1;
                }
                break;
            case CK_B:
                if (b == (ckB & 0xFF)) {
                    callback.accept(new UbxMessage(msgClass, msgId, payload));
                }
                state = State.SYNC1;
                break;
        }
    }

    private void updateChecksum(final int b) {
        ckA = (ckA + b) & 0xFF;
        ckB = (ckB + ckA) & 0xFF;
    }
}
