# Project: UBX Logger (Java)

This document defines the functional specifications and operational guardrails for the `ubx-logger` project. Instructions herein take precedence over general defaults.

## Functional Specification

### Objective
Provide a robust, high-performance Java application to parse u-blox UBX protocol messages (specifically `NAV-PVT`) from a binary serial stream on MacOS.

### Technical Stack
- **Language**: Java 25 (utilizing modern features like Records and Pattern Matching).
- **Build System**: Maven.
- **Dependencies**: `jSerialComm` for platform-independent serial I/O.
- **Platform**: Optimized for MacOS device naming and serial behaviors.

### Core Logic Requirements
- **Protocol Engine**: Must use a state-machine based approach for byte-by-byte parsing to ensure memory efficiency and resilience against stream noise.
- **Checksum**: Rigorous implementation of the UBX Fletcher-8 algorithm.
- **Data Decoding**: Precise mapping of the `NAV-PVT` payload using Little-Endian byte order and the defined `PAYLOAD_LENGTH` constant.
- **Serial Management**: Proper lifecycle handling (open/close) and support for user-selectable ports via hierarchical configuration.

## Guardrails & Standards

### Implementation Standards
- **Configuration Hierarchy**: Always use the `Configuration` class to access external settings. Maintain the priority order: Environment Variables > System Properties > Property Files.
- **Binary Safety**: Always use `ByteBuffer` with explicit `ByteOrder.LITTLE_ENDIAN` for multi-byte field extraction.
- **Immutability**: Use the `final` modifier for all variable declarations, parameters, and fields where appropriate to ensure code safety and clarity.
- **No Magic Numbers**: All protocol-specific values (Class IDs, Message IDs, Payload Lengths) must be defined as static constants within their respective records or classes.
- **Idiomatic Java**: Prefer `record` types for data transfer objects and `sealed` interfaces where appropriate for protocol hierarchy.
- **Surgical Edits**: When modifying existing code, maintain the exact architectural patterns (e.g., the parser's state machine).
- **Documentation Integrity**: `README.md` must be updated concurrently with any changes to application functionality, configuration parameters, or build requirements to ensure it remains a truthful representation of the project state.
- **Documentation-Code Coupling**: Any structural refactoring—including renaming classes, interfaces, or configuration keys—**MUST** be coupled with a comprehensive audit of `README.md`, `GEMINI.md`, and any project-level documentation. This audit must occur in the same turn as the code change to ensure the documentation remains a single source of truth for the project's current state.
- **Testing**: Every functional change must be accompanied by a unit test (in `src/test/java`) utilizing captured or synthetic hex strings.

### Project Guardrails
- **No Side Effects**: Do not stage or commit changes to Git unless explicitly directed.
- **MacOS Focus**: Ensure serial port discovery logic accounts for `/dev/tty.usbserial-*` patterns common on Darwin.
- **Error Handling**: Implement non-blocking or resilient reading patterns; a single malformed packet must not crash the stream consumer.
- **Java Version**: Strictly target Java 25. Avoid legacy libraries or patterns that conflict with modern JVM features.
- **Maven Versions**: All Maven plugins and dependencies must be maintained at their latest stable versions that are compatible with Java 25. Regular checks for updates are required.

## Future Prompt Context
When extending this project (e.g., adding `NAV-POSLLH` or `NAV-VELNED`):
1.  Extend the `UbxParser` state machine or callback system.
2.  Create corresponding `record` models implementing `INavMessage` in `com.ubx`.
3.  Update the `Main` listener to dispatch new message types.
