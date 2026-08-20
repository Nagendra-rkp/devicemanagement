package com.example.devicemonitor.demo.config;

import com.example.devicemonitor.demo.dtos.DeviceTelemetryEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class DeviceWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(DeviceWebSocketHandler.class);
    private final ObjectMapper objectMapper;

    public DeviceWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Key  : DeviceId
     * Value: Subscribers
     */
    private final Map<String, Set<WebSocketSession>> deviceSubscriptions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("Client Connected. Session Id : {}", session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        deviceSubscriptions.values().forEach(set -> set.remove(session));
        log.info("Client Disconnected. Session Id : {}", session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        log.info("Received Message : {}", message.getPayload());
        JsonNode node = objectMapper.readTree(message.getPayload());
        String action = node.get("action").asText();
        String deviceId = node.get("deviceId").asText();
        if ("subscribe".equalsIgnoreCase(action)) {
            deviceSubscriptions.computeIfAbsent(deviceId, k -> ConcurrentHashMap.newKeySet()).add(session);
            log.info("Session {} subscribed to {}", session.getId(), deviceId);
            session.sendMessage(new TextMessage("Subscribed to " + deviceId));
        } else if ("unsubscribe".equalsIgnoreCase(action)) {
            unsubscribe(session, deviceId);
            session.sendMessage(new TextMessage("Unsubscribed from " + deviceId));
        }
    }

    private void unsubscribe(WebSocketSession session, String deviceId) {
        Set<WebSocketSession> subscribers = deviceSubscriptions.get(deviceId);
        if (subscribers != null) {
            subscribers.remove(session);
            log.info("Session {} unsubscribed from {}", session.getId(), deviceId);
            if (subscribers.isEmpty()) {
                deviceSubscriptions.remove(deviceId);
            }
        }
    }

    public void sendToSubscribers(DeviceTelemetryEvent event) {
        try {
            Set<WebSocketSession> subscribers = deviceSubscriptions.get(event.getDeviceId());
            if (subscribers == null || subscribers.isEmpty()) {
                log.info("No Subscribers Found For Device {}", event.getDeviceId());
                return;
            }
            String json = objectMapper.writeValueAsString(event);
            log.info("Sending Event To {} Subscribers For Device {}", subscribers.size(), event.getDeviceId());
            for (WebSocketSession session : subscribers) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(json));
                    log.info("Event Sent To Session {}", session.getId());
                }
            }
        } catch (Exception e) {

            log.error("Error While Sending Event", e);
        }
    }
}