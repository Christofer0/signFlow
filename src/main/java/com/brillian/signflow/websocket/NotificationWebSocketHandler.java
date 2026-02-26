package com.brillian.signflow.websocket;

import com.brillian.signflow.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private final JwtTokenProvider tokenProvider;
    private final ObjectMapper objectMapper;

    // Store active connections: userId -> WebSocketSession
    private final Map<UUID, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket connection established: {}", session.getId());

        // Get JWT token from query params or headers
        String token = extractToken(session);
        
        if (token != null && tokenProvider.validateToken(token)) {
            String userId = tokenProvider.getUserIdFromJWT(token);
            UUID userUUID = UUID.fromString(userId);
            
            // Store session
            sessions.put(userUUID, session);
            
            // Store userId in session attributes
            session.getAttributes().put("userId", userUUID);
            
            log.info("User {} connected to WebSocket", userId);
            
            // Send welcome message
            sendMessage(session, Map.of(
                "type", "CONNECTED",
                "message", "WebSocket connection established"
            ));
        } else {
            log.warn("Invalid token, closing connection");
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Invalid token"));
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        log.info("Received message from {}: {}", session.getId(), message.getPayload());
        
        // Handle incoming messages from client (optional)
        // Example: client sends "ping", server responds "pong"
        String payload = message.getPayload();
        
        if ("ping".equals(payload)) {
            sendMessage(session, Map.of("type", "PONG", "timestamp", System.currentTimeMillis()));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        UUID userId = (UUID) session.getAttributes().get("userId");
        
        if (userId != null) {
            sessions.remove(userId);
            log.info("User {} disconnected from WebSocket", userId);
        }
        
        log.info("WebSocket connection closed: {} - {}", session.getId(), status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket transport error for session {}", session.getId(), exception);
        session.close(CloseStatus.SERVER_ERROR);
    }

    // ========================================
    // PUBLIC METHODS - Called by NotificationService
    // ========================================

    /**
     * Send notification to specific user
     */
    public void sendNotificationToUser(UUID userId, Object notification) {
        WebSocketSession session = sessions.get(userId);
        
        if (session != null && session.isOpen()) {
            try {
                sendMessage(session, Map.of(
                    "type", "NEW_NOTIFICATION",
                    "data", notification
                ));
                log.info("Notification sent to user {} via WebSocket", userId);
            } catch (Exception e) {
                log.error("Failed to send notification to user {}", userId, e);
            }
        } else {
            log.debug("User {} not connected to WebSocket", userId);
        }
    }

    /**
     * Broadcast notification to all connected users
     */
    public void broadcastNotification(Object notification) {
        sessions.forEach((userId, session) -> {
            if (session.isOpen()) {
                try {
                    sendMessage(session, Map.of(
                        "type", "BROADCAST",
                        "data", notification
                    ));
                } catch (Exception e) {
                    log.error("Failed to broadcast to user {}", userId, e);
                }
            }
        });
    }

    /**
     * Get count of connected users
     */
    public int getConnectedUserCount() {
        return sessions.size();
    }

    /**
     * Check if user is connected
     */
    public boolean isUserConnected(UUID userId) {
        return sessions.containsKey(userId) && sessions.get(userId).isOpen();
    }

    // ========================================
    // HELPER METHODS
    // ========================================

    private String extractToken(WebSocketSession session) {
        // Option 1: From query params: ws://localhost:8080/ws/notifications?token=xxx
        String query = session.getUri().getQuery();
        if (query != null && query.startsWith("token=")) {
            return query.substring(6);
        }
        
        // Option 2: From handshake headers
        // session.getHandshakeHeaders().getFirst("Authorization")
        
        return null;
    }

    private void sendMessage(WebSocketSession session, Object payload) throws IOException {
        String json = objectMapper.writeValueAsString(payload);
        session.sendMessage(new TextMessage(json));
    }
}