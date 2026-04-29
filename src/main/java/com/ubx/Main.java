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

        // Determine which device to use
        // Priority: Command line arg > Configuration (File/Env/SysProp)
        String targetDevice = null;
        if (args.length > 0) {
            targetDevice = args[0];
        } else {
            targetDevice = config.getSerialDevice();
        }

        SerialPort comPort = null;

        if (targetDevice != null) {
            // 1. Try finding by system port name (e.g., tty.usbserial-10)
            for (final SerialPort port : ports) {
                if (port.getSystemPortName().equalsIgnoreCase(targetDevice)) {
                    comPort = port;
                    break;
                }
            }

            // 2. Try as a port index if finding by name failed
            if (comPort == null) {
                try {
                    final int portIndex = Integer.parseInt(targetDevice);
                    if (portIndex >= 0 && portIndex < ports.length) {
                        comPort = ports[portIndex];
                    }
                } catch (final NumberFormatException ignored) {
                    // Not an index
                }
            }
        }

        if (comPort == null) {
            System.err.println("Requested device not found or not specified.");
            System.err.println("Available serial devices:");
            for (int i = 0; i < ports.length; i++) {
                System.out.printf("[%d] %s (%s)%n", i, ports[i].getSystemPortName(), ports[i].getDescriptivePortName());
            }
            return;
        }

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
            if (msg.msgClass() == INavMessage.MSG_CLASS) {
                final INavMessage navMsg;
                if (msg.msgId() == NavPvtMessage.MSG_ID) {
                    try {
                        navMsg = NavPvtMessage.parse(msg.payload());
                    } catch (final Exception e) {
                        System.err.println("Error parsing NAV-PVT: " + e.getMessage());
                        return;
                    }
                } else {
                    navMsg = INavMessage.parse(msg.msgClass(), msg.msgId(), msg.payload());
                }

                // Handle the message based on its concrete type
                switch (navMsg) {
                    case NavPvtMessage pvt -> System.out.println(pvt);
                    case GenericNavMessage generic -> System.out.println(generic);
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
