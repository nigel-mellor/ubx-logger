package com.ubx;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Represents a UBX-NAV-PVT message (Navigation Position Velocity Time Solution).
 * Class 0x01, ID 0x07, Length 92 bytes.
 */
public record NavPvtMessage(
    byte[] payload,
    long iTOW,     // ms
    int year,
    int month,
    int day,
    int hour,
    int min,
    int sec,
    int valid,
    long tAcc,     // ns
    int nano,      // ns
    int fixType,
    int flags,
    int flags2,
    int numSV,
    double lon,    // deg
    double lat,    // deg
    double height, // mm
    double hMSL,   // mm
    long hAcc,     // mm
    long vAcc,     // mm
    double velN,   // mm/s
    double velE,   // mm/s
    double velD,   // mm/s
    double gSpeed, // mm/s
    double headMot,// deg
    long sAcc,     // mm/s
    long headAcc,  // deg
    int pDOP,
    int flags3,
    double headVeh,// deg
    short magDec,  // deg
    int magAcc     // deg
) implements INavMessage {
    public static final int MSG_ID = 0x07;
    public static final int PAYLOAD_LENGTH = 92;

    @Override
    public int msgClass() {
        return MSG_CLASS;
    }

    @Override
    public int msgId() {
        return MSG_ID;
    }

    public static NavPvtMessage parse(final byte[] payload) {
        if (payload.length != PAYLOAD_LENGTH) {
            throw new IllegalArgumentException("Payload length must be " + PAYLOAD_LENGTH + ", got " + payload.length);
        }

        final ByteBuffer buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);

        final long iTOW = Integer.toUnsignedLong(buffer.getInt());
        final int year = buffer.getShort();
        final int month = buffer.get() & 0xFF;
        final int day = buffer.get() & 0xFF;
        final int hour = buffer.get() & 0xFF;
        final int min = buffer.get() & 0xFF;
        final int sec = buffer.get() & 0xFF;
        final int valid = buffer.get() & 0xFF;
        final long tAcc = Integer.toUnsignedLong(buffer.getInt());
        final int nano = buffer.getInt();
        final int fixType = buffer.get() & 0xFF;
        final int flags = buffer.get() & 0xFF;
        final int flags2 = buffer.get() & 0xFF;
        final int numSV = buffer.get() & 0xFF;
        final double lon = buffer.getInt() * 1e-7;
        final double lat = buffer.getInt() * 1e-7;
        final double height = buffer.getInt(); // mm
        final double hMSL = buffer.getInt();   // mm
        final long hAcc = Integer.toUnsignedLong(buffer.getInt());
        final long vAcc = Integer.toUnsignedLong(buffer.getInt());
        final double velN = buffer.getInt();
        final double velE = buffer.getInt();
        final double velD = buffer.getInt();
        final double gSpeed = buffer.getInt();
        final double headMot = buffer.getInt() * 1e-5;
        final long sAcc = Integer.toUnsignedLong(buffer.getInt());
        final long headAcc = Integer.toUnsignedLong(buffer.getInt());
        final int pDOP = buffer.getShort() & 0xFFFF;
        final int flags3 = buffer.getShort() & 0xFFFF;
        buffer.getInt(); // Reserved
        final double headVeh = buffer.getInt() * 1e-5;
        final short magDec = buffer.getShort();
        final int magAcc = buffer.getShort() & 0xFFFF;

        return new NavPvtMessage(
            payload,
            iTOW, year, month, day, hour, min, sec, valid, tAcc, nano,
            fixType, flags, flags2, numSV, lon, lat, height, hMSL, hAcc, vAcc,
            velN, velE, velD, gSpeed, headMot, sAcc, headAcc, pDOP, flags3,
            headVeh, magDec, magAcc
        );
    }

    @Override
    public String toString() {
        return String.format(
            "NAV-PVT: %04d-%02d-%02d %02d:%02d:%02d.%09d, iTOW: %d, Valid: %d, tAcc: %d, Fix: %d, Flags: %d, Flags2: %d, SVs: %d, " +
            "Lat: %.7f, Lon: %.7f, Height: %.1fmm, hMSL: %.1fmm, hAcc: %dmm, vAcc: %dmm, " +
            "VelN: %.1fmm/s, VelE: %.1fmm/s, VelD: %.1fmm/s, gSpeed: %.1fmm/s, HeadMot: %.5fdeg, sAcc: %dmm/s, HeadAcc: %ddeg, " +
            "pDOP: %d, Flags3: %d, HeadVeh: %.5fdeg, MagDec: %.1fdeg, MagAcc: %ddeg",
            year, month, day, hour, min, sec, nano, iTOW, valid, tAcc, fixType, flags, flags2, numSV,
            lat, lon, height, hMSL, hAcc, vAcc,
            velN, velE, velD, gSpeed, headMot, sAcc, headAcc,
            pDOP, flags3, headVeh, magDec / 10.0, magAcc
        );
    }
}
