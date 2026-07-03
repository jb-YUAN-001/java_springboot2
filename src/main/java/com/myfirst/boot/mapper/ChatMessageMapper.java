package com.myfirst.boot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.myfirst.boot.entity.po.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    /**
     * 查询用户未读私聊离线消息，联表sys_user获取发送人nickname
     * @param userId 当前登录用户ID（接收消息人）
     * @return 离线消息列表（携带sys_user.nickname）
     */
    List<ChatMessage> getOfflinePrivateMessages(@Param("userId") Long userId);

    /**
     * 分页查询用户未读私聊离线消息（联表sys_user获取发送人nickname）
     */
    List<ChatMessage> getOfflinePrivateMessagesPage(@Param("userId") Long userId,
                                                     @Param("offset") int offset,
                                                     @Param("limit") int limit);
}
