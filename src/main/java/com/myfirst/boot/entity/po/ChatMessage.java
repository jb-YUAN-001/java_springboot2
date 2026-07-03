package com.myfirst.boot.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("chat_message")
public class ChatMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long fromUserId;

    private String fromName;

    private Long toUserId;

    private String content;

    // 联表查询临时字段，接收sys_user.nickname
    @TableField(exist = false)
    private String nickname;

    /**
     * 1-群聊 2-私聊
     */
    private Integer type;

    /**
     * 0-未读 1-已读
     */
    private Integer isRead;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
