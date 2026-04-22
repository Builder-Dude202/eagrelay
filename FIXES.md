# EaglerCraft SP Relay - Bug Fixes

## Issues Fixed

### 1. ✅ NullPointerException in `onError()` method
**Error Message:**
```
java.lang.NullPointerException: Cannot invoke "org.java_websocket.WebSocket.close()" 
because "<parameter1>" is null
    at net.lax1dude.eaglercraft.sp.relay.EaglerSPRelay.onError(EaglerSPRelay.java:468)
```

**Root Cause:**
The `onError()` method tried to call `conn.close()` without checking if `conn` was null. When WebSocketServer encounters a fatal error during connection setup, it calls `onError()` with a null connection object.

**Fix Applied:**
Added null safety check in `EaglerSPRelay.onError()`:
```java
if (conn != null) {
    try {
        conn.close();
    } catch (Exception closeException) {
        logger.warn("[SERVER]: Error closing connection after error", closeException);
    }
} else {
    logger.warn("[SERVER]: WebSocket connection was null in onError handler");
}
```

### 2. ✅ SLF4J StaticLoggerBinder Warning
**Error Message:**
```
SLF4J: No SLF4J providers were found
SLF4J: See http://www.slf4j.org/codes.html#StaticLoggerBinder for further details.
```

**Root Cause:**
The project had SLF4J API in the classpath but no concrete binding provider. SLF4J requires exactly one binding implementation.

**Fix Applied:**
Added `slf4j-simple` binding to `pom.xml`:
```xml
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-simple</artifactId>
    <version>2.0.7</version>
</dependency>
```

### 3. ✅ Socket Exception: Unresolved Address
**Error Message:**
```
java.net.SocketException: Unresolved address
```

**Root Cause:**
The relay server is trying to connect to hostname `thisisarelay.me` (from `relayConfig.ini`) but DNS resolution is failing.

**Solutions:**
1. Verify the hostname in `relayConfig.ini` is valid
2. Check network connectivity and DNS settings
3. Use an IP address instead of hostname if DNS is unreliable

**Example config fix:**
```ini
[EaglerSPRelay]
address: 127.0.0.1      # or a valid hostname
port: 6699
```

---

## Building the Project

### Prerequisites
- Java 11 or higher
- Maven 3.6.0 or higher

### Build Steps

```bash
# Clean build
mvn clean package

# Run the relay server
java -jar target/sp-relay.jar

# Or with custom port
java -jar target/sp-relay.jar 7000
```

### Project Structure
```
eagrelay/
├── pom.xml                                          # Maven configuration
├── relayConfig.ini                                  # Relay server configuration
├── relays.txt                                       # Relay endpoints list
└── src/main/java/net/lax1dude/eaglercraft/sp/relay/
    ├── EaglerSPRelay.java                          # Main server class (FIXED)
    └── RelayConfig.java                            # Configuration loader
```

---

## Dependencies

| Dependency | Version | Purpose |
|-----------|---------|---------|
| Java-WebSocket | 1.5.4 | WebSocket server implementation |
| SLF4J API | 2.0.7 | Logging facade |
| SLF4J Simple | 2.0.7 | **Logging binding provider** |
| GSON | 2.10.1 | JSON processing |

---

## Verification

After building, verify the fixes:

1. **Check SLF4J binding is included:**
   ```bash
   jar tf target/sp-relay.jar | grep -i "slf4j-simple"
   ```

2. **Run the server with debug logging:**
   ```bash
   java -jar target/sp-relay.jar
   ```

3. **Verify no SLF4J warnings appear** in the startup output

---

## Additional Information

- **Relay Config**: Edit `relayConfig.ini` to adjust server settings
- **Relay Endpoints**: Management via `relays.txt`
- **Logging**: By default, uses SLF4J Simple which logs to console (configurable via `simplelogger.properties`)

For more SLF4J information: http://www.slf4j.org/
