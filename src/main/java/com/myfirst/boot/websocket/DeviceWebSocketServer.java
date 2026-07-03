package com.myfirst.boot.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.net.URI;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * DeviceWebSocketServer
 * 说明：专用于设备数据订阅的 WebSocket 入口
 * 客户端连接示例：ws://host:port/socket/device?deviceid=device-01
 * 支持同时多个客户端订阅同一 deviceId
 */
@Slf4j
@Component
@ServerEndpoint("/socket/device")
public class DeviceWebSocketServer {

    private static final Map<String, Set<Session>> DEVICE_SUB_MAP = new ConcurrentHashMap<>();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private String deviceId;
    private Session session;

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        try {
            this.session = session;
            URI uri = session.getRequestURI();
            String query = uri.getQuery();
            String dId = null;
            if (query != null) {
                for (String part : query.split("&")) {
                    String[] kv = part.split("=", 2);
                    if (kv.length == 2 && ("deviceid".equalsIgnoreCase(kv[0]) || "devideid".equalsIgnoreCase(kv[0]) )) {
                        dId = kv[1];
                        break;
                    }
                }
            }
            if (dId == null) {
                // 尝试路径参数兼容旧客户端
                String pathParam = session.getPathParameters().get("deviceId");
                if (pathParam != null) dId = pathParam;
            }
            if (dId == null) {
                log.warn("未提供 deviceid，拒绝连接");
                try { session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "deviceid required")); } catch (Exception ignored) {}
                return;
            }

            this.deviceId = dId;
            DEVICE_SUB_MAP.computeIfAbsent(deviceId, k -> new CopyOnWriteArraySet<>()).add(session);
            log.info("设备订阅连接 deviceId={}，当前订阅数={} ", deviceId, DEVICE_SUB_MAP.get(deviceId).size());
        } catch (Exception e) {
            log.error("Device onOpen 错误", e);
        }
    }

    @OnMessage
    public void onMessage(String msg) {
        // 设备订阅端通常不发消息，这里可根据需要扩展（如心跳/控制）
    }

    @OnClose
    public void onClose() {
        if (deviceId != null) {
            Set<Session> set = DEVICE_SUB_MAP.get(deviceId);
            if (set != null) {
                set.remove(session);
                if (set.isEmpty()) DEVICE_SUB_MAP.remove(deviceId);
            }
            log.info("设备订阅断开 deviceId={}，剩余订阅={} ", deviceId, DEVICE_SUB_MAP.getOrDefault(deviceId, Collections.emptySet()).size());
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("Device session 异常 deviceId={}", deviceId, throwable);
    }

    /**
     * 向订阅了指定 deviceId 的所有客户端发送消息
     */
    public static void sendToDeviceSubscribers(String deviceId, String message) {
        Set<Session> set = DEVICE_SUB_MAP.get(deviceId);
        if (set == null || set.isEmpty()) return;
        for (Session s : set) {
            if (s.isOpen()) {
                try {
                    s.getAsyncRemote().sendText(message, res -> {
                        if (!res.isOK()) log.error("推送到设备订阅客户端失败 deviceId={}, ex={}", deviceId, res.getException());
                    });
                } catch (Exception e) {
                    log.error("发送异常 deviceId={}", deviceId, e);
                }
            }
        }
    }

    /**
     * 向所有设备订阅客户端广播（谨慎使用）
     */
    public static void broadcastToAllDevices(String message) {
        for (Map.Entry<String, Set<Session>> e : DEVICE_SUB_MAP.entrySet()) {
            sendToDeviceSubscribers(e.getKey(), message);
        }
    }
}
