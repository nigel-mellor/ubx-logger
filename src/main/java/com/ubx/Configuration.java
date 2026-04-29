package com.ubx;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Handles application configuration with support for property files,
 * environment variables, and system properties.
 * 
 * Priority: Environment Variables > System Properties > application.properties
 */
public final class Configuration {
    private static final String DEFAULT_PROPERTIES_FILE = "application.properties";
    private final Properties props = new Properties();

    public Configuration() {
        loadFromFile();
    }

    private void loadFromFile() {
        try (final InputStream input = getClass().getClassLoader().getResourceAsStream(DEFAULT_PROPERTIES_FILE)) {
            if (input != null) {
                props.load(input);
            }
        } catch (final IOException e) {
            System.err.println("Warning: Could not load " + DEFAULT_PROPERTIES_FILE);
        }
    }

    public String get(final String key) {
        // 1. Environment Variable (e.g., SERIAL_PORT)
        final String envVarName = key.replace('.', '_').toUpperCase();
        final String envVar = System.getenv(envVarName);
        if (envVar != null) return envVar;

        // 2. System Property (e.g., -Dserial.port)
        final String sysProp = System.getProperty(key);
        if (sysProp != null) return sysProp;

        // 3. Property File
        return props.getProperty(key);
    }

    public int getInt(final String key, final int defaultValue) {
        final String val = get(key);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val);
        } catch (final NumberFormatException e) {
            return defaultValue;
        }
    }

    // Convenience getters
    public String getSerialDevice() { return get("serial.device"); }
    public int getSerialBaud() { return getInt("serial.baudrate", 38400); }
    public int getSerialDataBits() { return getInt("serial.databits", 8); }
    public int getSerialStopBits() { return getInt("serial.stopbits", 1); }
    public int getSerialParity() { return getInt("serial.parity", 0); }
}
