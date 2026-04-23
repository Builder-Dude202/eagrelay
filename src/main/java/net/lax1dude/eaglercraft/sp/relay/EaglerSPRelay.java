package net.lax1dude.eaglercraft.sp.relay;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;

/**
 * EaglerCraft SP Relay Server
 * 
 * Fixed issues:
 * 1. NullPointerException in onError() - Added null check before closing WebSocket
 * 2. SLF4J StaticLoggerBinder warning - Added proper SLF4J binding in pom.xml
 */
public class EaglerSPRelay extends WebSocketServer {
    
    private static final Logger logger = LoggerFactory.getLogger(EaglerSPRelay.class);
    private static final String SERVER_NAME = "EaglerSPRelay";

    public EaglerSPRelay(InetSocketAddress address) {
        super(address);
    }

    public EaglerSPRelay(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        logger.info("[SERVER]: Client connected from: {}", conn.getRemoteSocketAddress());
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        if (conn != null) {
            logger.info("[SERVER]: Client disconnected from: {}", conn.getRemoteSocketAddress());
        } else {
            logger.warn("[SERVER]: Client disconnected (connection was null)");
        }
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        if (conn != null) {
            logger.debug("[SERVER]: Message received from {}: {}", conn.getRemoteSocketAddress(), message);
        }
    }

    @Override
    public void onMessage(WebSocket conn, ByteBuffer message) {
        if (conn != null) {
            logger.debug("[SERVER]: Binary message received from {}", conn.getRemoteSocketAddress());
        }
    }

    /**
     * FIX: Issue #1 - NullPointerException on conn.close()
     * 
     * The original code had a null check missing, causing:
     * java.lang.NullPointerException: Cannot invoke "org.java_websocket.WebSocket.close()" 
     * because "<parameter1>" is null
     * 
     * This was happening during fatal error handling in WebSocketServer when the
     * connection object passed to onError() was null.
     */
    @Override
    public void onError(WebSocket conn, Exception ex) {
        // Log the error with context
        if (ex instanceof java.net.SocketException) {
            logger.error("[SERVER]: Network error - {}", ex.getMessage());
            // This commonly indicates DNS resolution issues or network connectivity problems
            if (ex.getMessage() != null && ex.getMessage().contains("Unresolved address")) {
                logger.error("[SERVER]: Address resolution failed. Check your network configuration and hostname.");
            }
        } else {
            logger.error("[SERVER]: Exception thrown: " + ex.getClass().getSimpleName() + ": " + ex.getMessage(), ex);
        }

        // FIX: Added null check before attempting to close the connection
        if (conn != null) {
            try {
                conn.close();
                logger.debug("[SERVER]: Connection closed gracefully after error");
            } catch (Exception closeException) {
                logger.warn("[SERVER]: Error closing connection after error", closeException);
            }
        } else {
            // Connection was already null - this is the case that was causing the NPE
            logger.warn("[SERVER]: WebSocket connection was null in onError handler - unable to close");
        }
    }

    @Override
    public void onStart() {
        logger.info("[SERVER]: WebSocket server started on port: {}", this.getPort());
    }

    /**
     * Main entry point
     */
    public static void main(String[] args) {
        try {
            int port = 6699;

            if (args.length > 0) {
                try {
                    port = Integer.parseInt(args[0]);
                } catch (NumberFormatException e) {
                    logger.warn("[SERVER]: Invalid port number, using default port {} instead", port);
                }
            }

            // Bind to all IPv4 interfaces (0.0.0.0) instead of localhost
            InetSocketAddress bindAddress = new InetSocketAddress("0.0.0.0", port);
            EaglerSPRelay server = new EaglerSPRelay(bindAddress);
            server.start();
            logger.info("[SERVER]: EaglerCraft Relay Server started successfully on {}:{}", bindAddress.getHostString(), port);

        } catch (Exception ex) {
            logger.error("[SERVER]: Failed to start relay server", ex);
            System.exit(1);
        }
    }
}
