package com.ubx;

import com.fazecast.jSerialComm.SerialPort;
import java.io.InputStream;

public class Main {
    public static void main(final String[] args) {
        final Configuration config = new Configuration();
        final SerialPort[] ports = SerialPort.getCommPorts();
        
        if (ports.length == 0) {
            System.err.println("No serial ports found.");
            return;
        }

        // Determine which port to use
        // Priority: Command line arg > Configuration (File/Env/SysProp) > default 0
        int portIndex = -1;
        
        if (args.length > 0) {
            try {
                portIndex = Integer.parseInt(args[0]);
            } catch (final NumberFormatException e) {
                System.err.println("Invalid port index in args, checking configuration...");
            }
        }

        if (portIndex == -1) {
            final String configPort = config.getSerialPort();
            try {
                portIndex = Integer.parseInt(configPort);
            } catch (final NumberFormatException e) {
                // Final fallback
            }
        }

        if (portIndex < 0 || portIndex >= ports.length) {
            System.err.println("Available serial ports:");
            for (int i = 0; i < ports.length; i++) {
                System.out.printf("[%d] %s (%s)%n", i, ports[i].getSystemPortName(), ports[i].getDescriptivePortName());
            }
            System.err.println("Port index " + portIndex + " out of range.");
            return;
        }

        final SerialPort comPort = ports[portIndex];
        System.out.printf("Opening port: %s...%n", comPort.getSystemPortName());

        comPort.setBaudRate(config.getSerialBaud());
        comPort.setNumDataBits(config.getSerialDataBits());
        comPort.setNumStopBits(config.getSerialStopBits());
        comPort.setParity(config.getSerialParity());

        if (!comPort.openPort()) {
            System.err.println("Failed to open port.");
            return;
        }
        
        System.out.printf("Port settings: %d baud, %d data bits, %d stop bits, %d parity%n", 
            comPort.getBaudRate(), comPort.getNumDataBits(), comPort.getNumStopBits(), comPort.getParity());


        final UbxParser parser = new UbxParser(msg -> {
            if (msg.msgClass() == Nav.MSG_CLASS) {
                if (msg.msgId() == NavPvt.MSG_ID) {
                    try {
                        final NavPvt navPvt = NavPvt.parse(msg.payload());
                        System.out.println(navPvt);
                    } catch (final Exception e) {
                        System.err.println("Error parsing NAV-PVT: " + e.getMessage());
                    }
                } else {
                    try {
                        final Nav genericNav = Nav.parse(msg.msgClass(), msg.msgId(), msg.payload());
                        System.out.println(genericNav);
                    } catch (final Exception e) {
                        System.err.println("Error reporting generic NAV: " + e.getMessage());
                    }
                }
            }
        });

        // On MacOS, certain serial drivers (especially for USB-to-serial adapters) can throw 
        // SerialPortTimeoutException even in blocking mode or during transient conditions. 
        // Using getInputStreamWithSuppressedTimeoutExceptions() ensures the stream behaves 
        // like a standard Java InputStream, returning 0 or blocking instead of throwing 
        // platform-specific timeout exceptions, which improves stability on Darwin.
        try (final InputStream in = comPort.getInputStreamWithSuppressedTimeoutExceptions()) {
            System.out.println("Listening for UBX packets (Press Ctrl+C to stop)...");
            final byte[] buffer = new byte[1024];
            while (true) {
                final int len = in.read(buffer);
                if (len == -1) break;
                for (int i = 0; i < len; i++) {
                    parser.processByte(buffer[i]);
                }
            }
        } catch (final Exception e) {
            System.err.println("Error reading from serial port: " + e.getMessage());
        } finally {
            comPort.closePort();
            System.out.println("Port closed.");
        }
    }
}
