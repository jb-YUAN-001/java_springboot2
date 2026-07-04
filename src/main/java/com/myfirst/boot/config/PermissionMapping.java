package com.myfirst.boot.config;

import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class PermissionMapping {
    private final AntPathMatcher matcher = new AntPathMatcher();
    private final List<Route> routes = new ArrayList<>();
    private final List<String> excluded = Arrays.asList(
            "/system/user/login",
            "/system/user/test/currentPerms",
            "/system/user/test/**",
            "/system/commonquery/**", // 通用分页查询
            "/doc.html",
            "/webjars/**",
            "/v2/api-docs",
            "/swagger-resources/**",
            "/swagger-ui.html",
            "/favicon.ico",
            "/ws/**",
            "/socket/**",
            "/upload/**",
            "/upload/*"
    );

    @PostConstruct
    public void init() {
        // 用户模块映射
        // 用户分页查询 - 权限: user:page:read
        routes.add(new Route("GET", "/system/user/page", "user:list"));
        // 用户新增 - 权限: user:add
        routes.add(new Route("POST", "/system/user/add", "user:add"));
        // 用户编辑 - 权限: user:update
        routes.add(new Route("PUT", "/system/user/update", "user:update"));
        // 用户启用/禁用 - 权限: user:status
        routes.add(new Route("PUT", "/system/user/status/*", "user:status"));
        // 删除用户（逻辑删除） - 权限: user:delete
        routes.add(new Route("DELETE", "/system/user/*", "user:delete"));
        // 查询用户权限列表 - 权限: user:perms:read
        // routes.add(new Route("GET", "/system/user/perms/*", "user:perms:read"));
        // 查询用户详情 - 权限: user:read
        // routes.add(new Route("GET", "/system/user/*", "user:read"));

        // 通用查询模块
        // 通用分页查询 - 权限: commonquery:page:read
        // routes.add(new Route("POST", "/system/commonquery/pagequery", "commonquery:page:read"));

        // 产品模块
        // 产品分页查询 - 权限: product:page
        routes.add(new Route("GET", "/system/product/page", "product:list"));
        // 查询产品详情 - 权限: product:read
        routes.add(new Route("GET", "/system/product/*", "product:read"));
        // 新增产品 - 权限: product:add
        routes.add(new Route("POST", "/system/product", "product:add"));
        // 修改产品信息 - 权限: product:update
        routes.add(new Route("PUT", "/system/product", "product:update"));
        // 删除单个产品 - 权限: product:delete
        routes.add(new Route("DELETE", "/system/product/*", "product:delete"));
        // 批量删除产品 - 权限: product:delete:batch
        routes.add(new Route("DELETE", "/system/product/batch", "product:delete:batch"));

        // 权限模块
        // 查询全部权限 - 权限: permission:list
        routes.add(new Route("GET", "/system/permission/list", "permission:list"));
        // 查询权限详情 - 权限: permission:read
        routes.add(new Route("GET", "/system/permission/*", "permission:read"));
        // 新增权限 - 权限: permission:add
        routes.add(new Route("POST", "/system/permission", "permission:add"));
        // 修改权限 - 权限: permission:update
        routes.add(new Route("PUT", "/system/permission", "permission:update"));
        // 删除权限（逻辑删除） - 权限: permission:delete
        routes.add(new Route("DELETE", "/system/permission/*", "permission:delete"));

        // 角色模块
        // 分页查询角色列表 - 权限: role:list:read
        routes.add(new Route("GET", "/system/role/list", "role:list"));
        // 查询角色详情 - 权限: role:read
        routes.add(new Route("GET", "/system/role/*", "role:read"));
        // 新增角色 - 权限: role:add
        routes.add(new Route("POST", "/system/role", "role:add"));
        // 修改角色 - 权限: role:update
        routes.add(new Route("PUT", "/system/role", "role:update"));
        // 删除角色（逻辑删除） - 权限: role:delete
        routes.add(new Route("DELETE", "/system/role/*", "role:delete"));
        // 查询角色已绑定的权限列表 - 权限: role:permissions:read
        routes.add(new Route("GET", "/system/role/*/permissions", "role:permissions:read"));
        // 给角色分配权限 - 权限: role:permissions:assign
        routes.add(new Route("POST", "/system/role/*/permissions", "role:permissions:assign"));

        // 聊天模块
        // 查询私聊消息 - 权限: chat:private:read
        routes.add(new Route("GET", "/system/chat/private/list", "chat:private:read"));
        // 查询群聊消息 - 权限: chat:group:read
        routes.add(new Route("GET", "/system/chat/group/list", "chat:group:read"));
        // 删除消息（逻辑删除） - 权限: chat:delete
        routes.add(new Route("DELETE", "/system/chat/*", "chat:delete"));
        // 后台推送消息给指定用户 - 权限: chat:push:private
        routes.add(new Route("POST", "/system/chat/push/private", "chat:push:private"));
        // 后台推送消息给全体在线用户 - 权限: chat:push:all
        routes.add(new Route("POST", "/system/chat/push/all", "chat:push:all"));
        // 批量标记私聊消息为已读 - 权限: chat:mark_read
        routes.add(new Route("POST", "/system/chat/mark-read", "chat:mark_read"));

        // 设备上报
        // 设备上报数据接口 - 权限: device:ingest
        routes.add(new Route("POST", "/system/device/ingest", "device:ingest"));

        // 文件上传
        // 单文件上传 - 权限: file:upload
         routes.add(new Route("POST", "/system/file/upload", "file:upload"));
        // 多文件上传 - 权限: file:upload:batch
         routes.add(new Route("POST", "/system/file/uploadBatch", "file:upload:batch"));
    }

    public String resolve(HttpServletRequest req) {
        String path = req.getRequestURI();
        String method = req.getMethod();
        for (Route r : routes) {
            if (("*".equals(r.method) || r.method.equalsIgnoreCase(method)) && matcher.match(r.pattern, path)) {
                return r.permission;
            }
        }
        return null;
    }

    public boolean isExcluded(String path) {
        for (String p : excluded) {
            if (matcher.match(p, path)) return true;
        }
        return false;
    }

   private static class Route {
        final String method;
        final String pattern;
        final String permission;

        Route(String method, String pattern, String permission) {
            this.method = method;
            this.pattern = pattern;
            this.permission = permission;
        }
    }
}
