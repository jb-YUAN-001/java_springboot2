package com.myfirst.boot.config;

import com.myfirst.boot.common.utils.JwtUtil;
import com.myfirst.boot.mapper.SysRolePermissionMapper;
import com.myfirst.boot.mapper.SysUserMapper;
import com.myfirst.boot.mapper.SysUserRoleMapper;
import com.myfirst.boot.mapper.SysRoleMapper;
import com.myfirst.boot.mapper.SysPermissionMapper;
import com.myfirst.boot.entity.po.SysUserRole;
import com.myfirst.boot.entity.po.SysRole;
import com.myfirst.boot.entity.po.SysPermission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Collections;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysRolePermissionMapper sysRolePermissionMapper;
    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;
    @Autowired
    private SysRoleMapper sysRoleMapper;
    @Autowired
    private SysPermissionMapper sysPermissionMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 支持多种方式传递 token：自定义 header token、标准 Authorization: Bearer <token>、或请求参数 token
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7).trim();
            }
        }
        if (token == null || token.isEmpty()) {
            token = request.getParameter("token");
        }
        if (token == null || token.isEmpty()) {
            // 无 token，跳过认证，由后续过滤器返回未认证响应
            filterChain.doFilter(request, response);
            return;
        }
        try {
            jwtUtil.verifyToken(token);
            Long userId = jwtUtil.getUserId(token);

            // 检查是否为 admin 用户（通过 username 或者角色 role_code 判断）
            boolean isAdmin = false;
            com.myfirst.boot.entity.po.SysUser currentUser = sysUserMapper.selectById(userId);
            if (currentUser != null && currentUser.getUsername() != null && currentUser.getUsername().equalsIgnoreCase("admin")) {
                isAdmin = true;
            }
            // 若 username 不是 admin，再检查角色是否包含 role_code = 'admin'
            if (!isAdmin) {
                List<SysUserRole> userRoles = sysUserRoleMapper.selectList(com.baomidou.mybatisplus.core.toolkit.Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId));
                if (userRoles != null && !userRoles.isEmpty()) {
                    for (SysUserRole ur : userRoles) {
                        SysRole role = sysRoleMapper.selectById(ur.getRoleId());
                        if (role != null && role.getRoleCode() != null && role.getRoleCode().equalsIgnoreCase("admin")) {
                            isAdmin = true;
                            break;
                        }
                    }
                }
            }

            List<SimpleGrantedAuthority> authorities;
            if (isAdmin) {
                // admin 获取所有权限列表并赋予
                List<SysPermission> allPerms = sysPermissionMapper.selectList(null);
                if (allPerms == null || allPerms.isEmpty()) {
                    authorities = Collections.singletonList(new SimpleGrantedAuthority("ADMIN"));
                } else {
                    // 将所有权限以及 ADMIN 标志一并赋予
                    java.util.List<SimpleGrantedAuthority> temp = allPerms.stream()
                            .map(SysPermission::getPermCode)
                            .filter(code -> code != null && !code.isEmpty())
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList());
                    // 添加 ADMIN 标志，便于快速判断
                    temp.add(new SimpleGrantedAuthority("ADMIN"));
                    authorities = temp;
                }
            } else {
                List<String> perms = sysRolePermissionMapper.getPermCodesByUserId(userId);
                authorities = perms == null ? Collections.emptyList() : perms.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());
            }

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userId, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
        }
        filterChain.doFilter(request, response);
    }
}
