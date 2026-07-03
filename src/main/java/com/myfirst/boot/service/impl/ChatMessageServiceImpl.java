package com.myfirst.boot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.myfirst.boot.entity.po.ChatMessage;
import com.myfirst.boot.entity.dto.ChatMessageDTO;
import com.myfirst.boot.mapper.ChatMessageMapper;
import com.myfirst.boot.service.ChatMessageService;
import com.myfirst.boot.websocket.ChatWebSocketServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {

    @Override
    public ChatMessage saveMessage(ChatMessageDTO dto) {
        ChatMessage msg = new ChatMessage();
        BeanUtils.copyProperties(dto, msg);
        // 默认未读状态
        msg.setIsRead(0);
        msg.setCreateTime(LocalDateTime.now());
        this.save(msg);
        return msg;
    }

    public List<ChatMessage> getOfflinePrivateMessages(Long userId) {
        QueryWrapper<ChatMessage> wrapper = new QueryWrapper<>();
        wrapper.eq("to_user_id", userId)
                .eq("is_read", 0)
                .eq("type", 2)
                .eq("deleted", 0)
                .orderByAsc("create_time")
                .select(
                        "id",
                        "type",
                        "from_user_id",
                        "from_name",
                        "to_user_id",
                        "content",
                        "is_read",
                        "create_time",
                        // 子查询拿昵称，用表名关联主表字段
                        "(SELECT nickname FROM sys_user su WHERE su.user_id = chat_message.from_user_id) AS nickname"
                );
        return this.list(wrapper);
    }

    @Override
    public void batchMarkRead(List<Long> msgIds) {
        if (msgIds == null || msgIds.isEmpty()) {
            return;
        }
        LambdaUpdateWrapper<ChatMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(ChatMessage::getId, msgIds)
                .set(ChatMessage::getIsRead, 1);
        this.update(wrapper);
    }

    @Override
    public void markSingleRead(Long msgId) {
        LambdaUpdateWrapper<ChatMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ChatMessage::getId, msgId)
                .set(ChatMessage::getIsRead, 1);
        this.update(wrapper);
    }

    // ========== 原有方法保持不变 ==========
    @Override
    public List<ChatMessage> getPrivateMsg(Long userId1, Long userId2) {
        QueryWrapper<ChatMessage> wrapper = new QueryWrapper<>();
        // 外层固定公共条件
        wrapper.eq("type", 2)
                // and 包裹互发条件，强制 OR 逻辑带括号，保证优先级正确
                .and(w -> w.eq("from_user_id", userId1).eq("to_user_id", userId2)
                        .or()
                        .eq("from_user_id", userId2).eq("to_user_id", userId1))
                .orderByAsc("create_time")
                // 指定查询列 + 子查询拿昵称
                .select(
                        "id",
                        "type",
                        "from_user_id",
                        "from_name",
                        "to_user_id",
                        "content",
                        "is_read",
                        "create_time",
                        "(SELECT nickname FROM sys_user su WHERE su.user_id = chat_message.from_user_id) AS nickname"
                );
        return this.list(wrapper);
    }

    @Override
    public List<ChatMessage> getGroupMsg() {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getType, 1)
                .orderByAsc(ChatMessage::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public boolean deleteMsg(Long msgId) {
        return this.removeById(msgId);
    }
    // 类内声明日志对象
    private static final Logger log = LoggerFactory.getLogger(ChatMessageServiceImpl.class);

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void pushMsgToUser(ChatMessageDTO dto) {
        ChatMessage msg = this.saveMessage(dto);
        dto.setId(msg.getId());
        try {
            String json = OBJECT_MAPPER.writeValueAsString(dto);
            // 发布到 Redis 私聊频道，由所有实例尝试投递到本地在线用户
            stringRedisTemplate.convertAndSend("chat:private", json);
            // 不在此处标记已读，订阅端在成功发送后可回调或记录
        } catch (Exception e) {
            log.error("发布私聊消息到Redis失败，msgId={}", msg.getId(), e);
        }
    }

    @Override
    public void pushMsgToAll(ChatMessageDTO dto) {
        ChatMessage msg = this.saveMessage(dto);
        dto.setId(msg.getId());
        try {
            String json = OBJECT_MAPPER.writeValueAsString(dto);
            // 发布到 Redis 群聊频道，所有实例订阅并在本地广播
            stringRedisTemplate.convertAndSend("chat:group", json);
        } catch (Exception e) {
            log.error("发布群聊消息到Redis失败，msgId={}", msg.getId(), e);
        }
    }

    @Override
    public List<ChatMessage> getOfflinePrivateMessages(Long userId, int offset, int limit) {
        return this.baseMapper.getOfflinePrivateMessagesPage(userId, offset, limit);
    }

}