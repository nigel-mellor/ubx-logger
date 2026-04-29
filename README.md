# UBX Logger

A robust, high-performance Java 25 application designed to parse u-blox UBX protocol messages from a binary serial stream. Currently optimized for `UBX-NAV-PVT` packets on MacOS.

## Features

- **Java 25 Ready**: Utilizes modern Java features including Records and the latest language primitives.
- **State-Machine Parser**: Implements a resilient byte-by-byte state machine to handle binary framing and stream noise.
- **NAV-PVT Support**: Full decoding of Navigation Position Velocity Time solutions (92-byte payload).
- **Cross-Platform Serial I/O**: Integrated with `jSerialComm` for reliable serial communication, with specific optimizations for MacOS device paths.
- **Immutable Data Models**: Uses Java Records for all protocol messages to ensure thread safety and data integrity.
- **Rigorous Verification**: Includes a comprehensive test suite with synthetic packet validation.

## Prerequisites

- **Java Development Kit (JDK) 25** or higher.
- **Apache Maven 3.9+**.
- A u-blox GNSS receiver connected via USB.

## Quick Start

### 1. Build the Project

```bash
mvn clean install
```

### 2. Run the Application

The application will list available serial ports on your system. You can select the port connected to your u-blox device.

```bash
mvn exec:java -Dexec.mainClass="com.ubx.Main"
```

To specify a port index directly:

```bash
mvn exec:java -Dexec.mainClass="com.ubx.Main" -Dexec.args="0"
```

## Platform Specifics

### MacOS Support
The application includes specific optimizations for MacOS (Darwin):
- **Serial Port Discovery**: Optimized to identify `/dev/tty.usbserial-*` devices.
- **Timeout Handling**: Uses `getInputStreamWithSuppressedTimeoutExceptions()` to handle aggressive timeout behaviors in certain MacOS USB-serial drivers, ensuring the input stream remains resilient and adheres to the standard Java `InputStream` contract.

## Protocol Support

The logger currently targets the **UBX-NAV-PVT** message (Class `0x01`, ID `0x07`). This message provides comprehensive navigation data:
- UTC Time and Date
- Fix Status (No Fix, 2D, 3D, GNSS+Dead Reckoning)
- Number of Satellites used
- Precise Latitude, Longitude, and Height (MSL)
- Ground Speed and Heading

## Architecture

- `UbxParser`: The core state engine that identifies sync characters (`0xB5 0x62`) and validates the Fletcher-8 checksum.
- `NavPvt`: A record-based decoder that transforms raw bytes into a typed navigation object.
- `Main`: Manages the serial port lifecycle and data streaming.

## Configuration

The application can be configured via `src/main/resources/application.properties`, environment variables, or system properties.

### Priority
1. **Environment Variables** (e.g., `SERIAL_BAUD=115200`)
2. **System Properties** (e.g., `-Dserial.baud=115200`)
3. **Property File** (`application.properties`)

### Settings
| Property | Env Var | Default | Description |
|----------|---------|---------|-------------|
| `serial.port` | `SERIAL_PORT` | `0` | Index of the serial port to use. |
| `serial.baudrate` | `SERIAL_BAUDRATE` | `38400` | Baud rate for the serial connection. |
| `serial.databits` | `SERIAL_DATABITS` | `8` | Number of data bits. |
| `serial.stopbits` | `SERIAL_STOPBITS` | `1` | Number of stop bits. |
| `serial.parity` | `SERIAL_PARITY` | `0` | Parity (0: None, 1: Odd, 2: Even, 3: Mark, 4: Space). |

## Development

### Running Tests

```bash
mvn test
```

### Extending the Parser

To add support for a new UBX message:
1. Define a new `record` in `com.ubx` (similar to `NavPvt`).
2. Define its Class, ID, and Length constants.
3. Update the parser callback in `Main.java` to handle the new message type.

## License

[Specify License - e.g., MIT or Apache 2.0]
