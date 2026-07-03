package com.myfirst.boot.entity.dto;
import lombok.Data;

/**
 * 聊天传输实体
 */
@Data
public class ChatMessageDTO {
    private Long id;
    // 消息类型：1群聊 2私聊
    private Integer type;
    // 发送人id
    private Long fromUserId;
    // 接收人id（私聊使用）
    private Long toUserId;
    // 发送人名称
    private String fromName;
    // 新增：发送人昵称（来自sys_user）
    private String nickname;
    // 消息内容
    private String content;
}
