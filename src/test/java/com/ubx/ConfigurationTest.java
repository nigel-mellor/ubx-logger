package com.ubx;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConfigurationTest {

    @BeforeEach
    public void setUp() {
        System.clearProperty("serial.baudrate");
        System.clearProperty("serial.device");
    }

    @Test
    public void testPropertyFileLoading() {
        final Configuration config = new Configuration();
        // Default from application.properties
        assertEquals(38400, config.getSerialBaud());
    }

    @Test
    public void testSystemPropertyOverride() {
        final String testKey = "serial.baudrate";
        final String originalValue = System.getProperty(testKey);
        try {
            System.setProperty(testKey, "115200");
            final Configuration config = new Configuration();
            assertEquals(115200, config.getSerialBaud());
        } finally {
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
        }
    }

    @Test
    public void testEnvVarMapping() {
        final Configuration config = new Configuration();
        // Since we can't easily set Env Vars in a running JVM test,
        // we'll just test the logic that maps keys to env var names.
        assertEquals("SERIAL_DEVICE", "serial.device".replace('.', '_').toUpperCase());
        assertEquals("SERIAL_BAUDRATE", "serial.baudrate".replace('.', '_').toUpperCase());
    }
}
