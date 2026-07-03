package com.myfirst.boot.entity.dto;

import lombok.Data;
import java.util.List;

@Data
public class OnlineUserDTO {
    // 消息类型 3=在线用户列表推送
    private Integer type;
    // 全部在线用户ID
    private List<Long> onlineUserIdList;
}
