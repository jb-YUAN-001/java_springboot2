package com.myfirst.boot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.myfirst.boot.entity.po.ChatMessage;
import com.myfirst.boot.entity.dto.ChatMessageDTO;

import java.util.List;

public interface ChatMessageService extends IService<ChatMessage> {

    /**
     * 保存聊天消息（返回带ID的实体）
     */
    ChatMessage saveMessage(ChatMessageDTO dto);

    /**
     * 查询用户的所有离线未读私聊消息
     */
    List<ChatMessage> getOfflinePrivateMessages(Long userId);

    // 分页版本，用于分批推送离线消息
    List<ChatMessage> getOfflinePrivateMessages(Long userId, int offset, int limit);

    /**
     * 批量标记消息为已读
     */
    void batchMarkRead(List<Long> msgIds);

    /**
     * 单条消息标记为已读
     */
    void markSingleRead(Long msgId);

    // 保留原有方法
    List<ChatMessage> getPrivateMsg(Long userId1, Long userId2);
    List<ChatMessage> getGroupMsg();
    boolean deleteMsg(Long msgId);
    void pushMsgToUser(ChatMessageDTO dto);
    void pushMsgToAll(ChatMessageDTO dto);
}
