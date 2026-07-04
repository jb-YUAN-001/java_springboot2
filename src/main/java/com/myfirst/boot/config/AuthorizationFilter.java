package com.myfirst.boot.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class AuthorizationFilter extends OncePerRequestFilter {

    @Autowired
    private PermissionMapping permissionMapping;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();

       // 排除无需鉴权的路径（登录、swagger 等）
        if (permissionMapping.isExcluded(path)) {
            filterChain.doFilter(request, response);
            return;
        }

       // 解析本次请求需要的权限标识
        String requiredPerm = permissionMapping.resolve(request);
        if (requiredPerm == null) {
            // 未在映射表中找到任何权限规则，默认拒绝（可按需修改为允许）
            writeForbidden(response, "无权限：未配置访问权限");
            return;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            writeForbidden(response, "无权限：未认证");
            return;
        }

        // 若用户包含 ADMIN 权限标记，直接通过（admin 不走权限校验）
        boolean isAdmin = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch(a -> "ADMIN".equalsIgnoreCase(a) || "ROLE_ADMIN".equalsIgnoreCase(a));
        if (isAdmin) {
            filterChain.doFilter(request, response);
            return;
        }

        boolean ok = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).anyMatch(a -> a.equals(requiredPerm));
        if (!ok) {
            writeForbidden(response, "无权限");
            return;
        }

        // 有权限，继续请求链
        filterChain.doFilter(request, response);
    }

    private void writeForbidden(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        // 简单 JSON 响应，遵循项目 R 结构
        String body = String.format("{\"code\":403,\"msg\":\"%s\"}", msg);
        response.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
    }
}
