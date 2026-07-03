package com.myfirst.boot.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myfirst.boot.entity.po.ChatMessage;
import com.myfirst.boot.entity.dto.ChatMessageDTO;
import com.myfirst.boot.entity.dto.OnlineUserDTO;
import com.myfirst.boot.service.ChatMessageService;
import com.myfirst.boot.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ChatWebSocketServer
 * 说明：专用于聊天消息的 WebSocket 入口
* 客户端连接示例：ws://host:port/socket/chat?chatid=123
 */
@Slf4j
@Component
@ServerEndpoint("/socket/chat")
public class ChatWebSocketServer {

    private static final Map<Long, Session> ONLINE_USER_MAP = new ConcurrentHashMap<>();
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    // 可配置的单批次离线消息大小
    private static final int OFFLINE_BATCH_SIZE = 50;

    // 静态注入Service
    private static ChatMessageService chatMessageService;
    private static SysUserService sysUserService;

    @Autowired
    public void setChatMessageService(ChatMessageService chatMessageService) {
        ChatWebSocketServer.chatMessageService = chatMessageService;
    }

    @Autowired
    public void setSysUserService(SysUserService sysUserService) {
        ChatWebSocketServer.sysUserService = sysUserService;
    }

    private Long currentUserId;
    private Session session;

    /**
     * 用户建立连接上线
     * 支持通过查询参数 chatid 指定用户 ID，例如：/ws/chat?chatid=123
     */
    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        try {
            this.session = session;
            URI uri = session.getRequestURI();
            String query = uri.getQuery();
            Long userId = null;
            if (query != null) {
                for (String part : query.split("&")) {
                    String[] kv = part.split("=", 2);
                    if (kv.length == 2 && ("chatid".equalsIgnoreCase(kv[0]) || "userid".equalsIgnoreCase(kv[0]))) {
                        userId = Long.valueOf(kv[1]);
                        break;
                    }
                }
            }
            if (userId == null) {
                // 尝试路径参数兼容旧客户端
                String userIdStr = session.getPathParameters().get("userId");
                if (userIdStr != null) userId = Long.valueOf(userIdStr);
            }

            if (userId == null) {
                log.warn("未提供 chatid，拒绝连接");
                try { session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "chatid required")); } catch (Exception ignored) {}
                return;
            }

            this.currentUserId = userId;
            ONLINE_USER_MAP.put(currentUserId, session);

            try {
                sysUserService.updateOnlineStatus(currentUserId, 1);
            } catch (Exception e) {
                log.error("用户{}上线更新在线状态失败", currentUserId, e);
            }

            log.info("用户【{}】上线，当前在线人数：{}", currentUserId, ONLINE_USER_MAP.size());

            Thread pushThread = new Thread(this::pushOfflineMessages);
            pushThread.setName("push-offline-" + currentUserId);
            pushThread.setDaemon(true);
            pushThread.start();

            sendOnlineUserList();
        } catch (Exception e) {
            log.error("Chat onOpen 错误", e);
        }
    }

    @OnMessage
    public void onMessage(String msg) {
        try {
            ChatMessageDTO message = OBJECT_MAPPER.readValue(msg, ChatMessageDTO.class);
            message.setFromUserId(this.currentUserId);
            message.setFromName("用户" + this.currentUserId);

            ChatMessage savedMsg = chatMessageService.saveMessage(message);
            message.setId(savedMsg.getId());

            if (message.getType() == 1) {
                sendGroupMsg(message);
            } else {
                boolean sendSuccess = sendPrivateMsg(message);
                if (sendSuccess) {
                    chatMessageService.markSingleRead(savedMsg.getId());
                }
            }
        } catch (Exception e) {
            log.error("消息解析异常", e);
        }
    }

    public static boolean sendPrivateMsg(ChatMessageDTO message) {
        Long toUserId = message.getToUserId();
        Session targetSession = ONLINE_USER_MAP.get(toUserId);
        if (targetSession != null && targetSession.isOpen()) {
            try {
                String json = OBJECT_MAPPER.writeValueAsString(message);
                targetSession.getAsyncRemote().sendText(json, sendResult -> {
                    if (!sendResult.isOK()) {
                        log.error("Async 推送私聊消息失败，用户{}，异常：{}", toUserId, sendResult.getException());
                    }
                });
                return true;
            } catch (Exception e) {
                log.error("序列化私聊消息失败，用户{}", toUserId, e);
                return false;
            }
        } else {
            log.info("用户{}不在线，消息已存入离线队列", toUserId);
            return false;
        }
    }

    public static void sendGroupMsg(ChatMessageDTO message) {
        try {
            String json = OBJECT_MAPPER.writeValueAsString(message);
            ONLINE_USER_MAP.values().forEach(s -> {
                if (s.isOpen()) {
                    s.getAsyncRemote().sendText(json, result -> {
                        if (!result.isOK()) {
                            log.error("群聊推送失败，target session异常：{}", result.getException());
                        }
                    });
                }
            });
        } catch (Exception e) {
            log.error("群聊消息推送失败", e);
        }
    }

    private void pushOfflineMessages() {
        try {
            int offset = 0;
            List<Long> totalMarked = new ArrayList<>();
            while (true) {
                List<ChatMessage> offlineList = chatMessageService.getOfflinePrivateMessages(this.currentUserId, offset, OFFLINE_BATCH_SIZE);
                if (offlineList == null || offlineList.isEmpty()) break;
                log.info("用户【{}】批量推送离线消息，offset={}, size={}", currentUserId, offset, offlineList.size());

                List<Long> successIds = new ArrayList<>();
                for (ChatMessage msg : offlineList) {
                    ChatMessageDTO dto = new ChatMessageDTO();
                    dto.setId(msg.getId());
                    dto.setType(msg.getType());
                    dto.setFromUserId(msg.getFromUserId());
                    dto.setFromName(msg.getFromName());
                    dto.setToUserId(msg.getToUserId());
                    dto.setContent(msg.getContent());
                    dto.setNickname(msg.getNickname());

                    boolean ok = false;
                    try {
                        session.getAsyncRemote().sendText(OBJECT_MAPPER.writeValueAsString(dto), res -> {
                            if (!res.isOK()) {
                                log.error("异步发送离线消息失败，msgId={}，用户={}", dto.getId(), currentUserId);
                            }
                        });
                        ok = true; // 认为已发出交付尝试成功
                    } catch (Exception ex) {
                        log.error("发送单条离线消息异常，msgId={}", msg.getId(), ex);
                    }

                    if (ok) successIds.add(msg.getId());
                }

                if (!successIds.isEmpty()) {
                    chatMessageService.batchMarkRead(successIds);
                    totalMarked.addAll(successIds);
                }

                if (offlineList.size() < OFFLINE_BATCH_SIZE) break;
                offset += OFFLINE_BATCH_SIZE;
            }

            log.info("用户【{}】离线消息推送完成，共标记{}条已读", currentUserId, totalMarked.size());
        } catch (Exception e) {
            log.error("推送离线消息异常，用户{}", currentUserId, e);
        }
    }

    @OnClose
    public void onClose() {
        ONLINE_USER_MAP.remove(currentUserId);
        try {
            sysUserService.updateOnlineStatus(currentUserId, 0);
        } catch (Exception e) {
            log.error("用户{}下线更新在线状态失败", currentUserId, e);
        }
        log.info("用户【{}】下线，当前在线人数：{}", currentUserId, ONLINE_USER_MAP.size());
        sendOnlineUserList();
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("用户{}连接异常", currentUserId, throwable);
    }

    private void sendOnlineUserList() {
        try {
            List<Long> onlineIds = new ArrayList<>(ONLINE_USER_MAP.keySet());
            OnlineUserDTO onlineMsg = new OnlineUserDTO();
            onlineMsg.setType(3);
            onlineMsg.setOnlineUserIdList(onlineIds);

            String json = OBJECT_MAPPER.writeValueAsString(onlineMsg);
            for (Session s : ONLINE_USER_MAP.values()) {
                if (s.isOpen()) {
                    s.getBasicRemote().sendText(json);
                }
            }
        } catch (Exception e) {
            log.error("推送在线用户列表失败", e);
        }
    }
}