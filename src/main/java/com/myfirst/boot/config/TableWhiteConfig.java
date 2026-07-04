package com.myfirst.boot.config;

import org.springframework.context.annotation.Configuration;
import java.util.Set;
import java.util.HashSet;

@Configuration
public class TableWhiteConfig {
    /**
     * 在这里维护所有放行的数据表、视图名称
     */
    public static final Set<String> ALLOW_TABLE = new HashSet<>();
    static {
        // 数据表
        ALLOW_TABLE.add("sys_user");
        ALLOW_TABLE.add("sys_role");
        ALLOW_TABLE.add("sys_user_role");
        // 你之前创建的视图
        ALLOW_TABLE.add("v_user_role_detail");
        // 后续新增表/视图在此继续追加
    }
}
