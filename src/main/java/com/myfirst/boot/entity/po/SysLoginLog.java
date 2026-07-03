package com.myfirst.boot.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_login_log")
public class SysLoginLog {
    @TableId(type = IdType.AUTO)
    private Long logId;
    private Long userId;
    private String username;
    private String loginIp;
    private LocalDateTime loginTime;
    private Integer status;
    private String msg;
    private String browser;
    private String os;
}
