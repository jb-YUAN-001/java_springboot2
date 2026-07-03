package com.myfirst.boot.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myfirst.boot.entity.dto.ChatMessageDTO;
import com.myfirst.boot.websocket.ChatWebSocketServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

@Component
public class ChatRedisSubscriber implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(ChatRedisSubscriber.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String channel = new String(message.getChannel());
            String body = new String(message.getBody());
            ChatMessageDTO dto = OBJECT_MAPPER.readValue(body, ChatMessageDTO.class);
            if ("chat:group".equals(channel)) {
                // 在本实例内广播
                ChatWebSocketServer.sendGroupMsg(dto);
            } else if ("chat:private".equals(channel)) {
                // 每个实例尝试投递给本地在线用户
                ChatWebSocketServer.sendPrivateMsg(dto);
            } else {
                log.warn("未识别的频道：{}", channel);
            }
        } catch (Exception e) {
            log.error("Redis订阅消息处理失败", e);
        }
    }
}
