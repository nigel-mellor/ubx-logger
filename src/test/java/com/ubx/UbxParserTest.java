package com.ubx;

import org.junit.jupiter.api.Test;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

public class UbxParserTest {

    @Test
    public void testNavPvtParsing() {
        // Sample UBX-NAV-PVT packet (header + payload + checksum)
        // Header: B5 62 [Class] [ID] [Length LSB] [Length MSB]
        final byte[] packet = new byte[6 + NavPvtMessage.PAYLOAD_LENGTH + 2];
        packet[0] = (byte)0xB5; packet[1] = (byte)0x62; // Sync
        packet[2] = (byte)INavMessage.MSG_CLASS;
        packet[3] = (byte)NavPvtMessage.MSG_ID;
        packet[4] = (byte)(NavPvtMessage.PAYLOAD_LENGTH & 0xFF);
        packet[5] = (byte)((NavPvtMessage.PAYLOAD_LENGTH >> 8) & 0xFF);

        // Fill payload with some recognizable data
        final ByteBuffer payloadBuf = ByteBuffer.allocate(NavPvtMessage.PAYLOAD_LENGTH).order(ByteOrder.LITTLE_ENDIAN);
        payloadBuf.putInt(0); // iTOW
        payloadBuf.putShort((short)2024); // year
        payloadBuf.put((byte)4); // month
        payloadBuf.put((byte)29); // day
        payloadBuf.put((byte)12); // hour
        payloadBuf.put((byte)30); // min
        payloadBuf.put((byte)0); // sec
        payloadBuf.put((byte)1); // valid
        payloadBuf.position(20); // Skip to fixType
        payloadBuf.put((byte)3); // fixType
        
        System.arraycopy(payloadBuf.array(), 0, packet, 6, NavPvtMessage.PAYLOAD_LENGTH);

        // Recalculate checksum for the packet
        int ckA = 0, ckB = 0;
        for (int i = 2; i < packet.length - 2; i++) {
            ckA = (ckA + (packet[i] & 0xFF)) & 0xFF;
            ckB = (ckB + ckA) & 0xFF;
        }
        packet[packet.length - 2] = (byte)ckA;
        packet[packet.length - 1] = (byte)ckB;

        final AtomicReference<NavPvtMessage> result = new AtomicReference<>();
        final UbxParser parser = new UbxParser(msg -> {
            if (msg.msgClass() == INavMessage.MSG_CLASS && msg.msgId() == NavPvtMessage.MSG_ID) {
                result.set(NavPvtMessage.parse(msg.payload()));
            }
        });

        for (final byte b : packet) {
            parser.processByte(b);
        }

        assertNotNull(result.get());
        assertEquals(2024, result.get().year());
        assertEquals(4, result.get().month());
        assertEquals(29, result.get().day());
        assertEquals(3, result.get().fixType());
    }

    @Test
    public void testGenericNavParsing() {
        // Sample UBX-NAV-POSLLH packet (Class 0x01, ID 0x02, Length 28)
        final int msgClass = 0x01;
        final int msgId = 0x02;
        final int payloadLen = 28;
        final byte[] packet = new byte[6 + payloadLen + 2];
        packet[0] = (byte)0xB5; packet[1] = (byte)0x62;
        packet[2] = (byte)msgClass;
        packet[3] = (byte)msgId;
        packet[4] = (byte)payloadLen;
        packet[5] = 0;

        // Checksum
        int ckA = 0, ckB = 0;
        for (int i = 2; i < packet.length - 2; i++) {
            ckA = (ckA + (packet[i] & 0xFF)) & 0xFF;
            ckB = (ckB + ckA) & 0xFF;
        }
        packet[packet.length - 2] = (byte)ckA;
        packet[packet.length - 1] = (byte)ckB;

        final AtomicReference<INavMessage> result = new AtomicReference<>();
        final UbxParser parser = new UbxParser(msg -> {
            if (msg.msgClass() == INavMessage.MSG_CLASS && msg.msgId() == 0x02) {
                result.set(INavMessage.parse(msg.msgClass(), msg.msgId(), msg.payload()));
            }
        });

        for (final byte b : packet) {
            parser.processByte(b);
        }

        assertNotNull(result.get());
        assertEquals(msgClass, result.get().msgClass());
        assertEquals(msgId, result.get().msgId());
        assertEquals(payloadLen, result.get().payload().length);
        assertTrue(result.get().toString().contains("Length 28"));
    }
}
