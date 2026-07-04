package com.myfirst.boot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean
    public AuthorizationFilter authorizationFilter() {
        return new AuthorizationFilter();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 配置请求授权规则
                // 关闭csrf，WebSocket握手无csrf令牌，否则403
                .csrf().disable()
                .authorizeRequests()
                .antMatchers("/socket/**").permitAll()
                // 放行 Knife4j & Swagger 全部资源 和 登录接口
                .antMatchers(
                        "/doc.html",
                        "/webjars/**",
                        "/v2/api-docs",
                        "/swagger-resources/**",
                        "/swagger-ui.html",
                        "/favicon.ico",
                        "/ws/**",
                        "/system/user/login"
                ).permitAll()
                // 其余所有请求需要认证（具体权限由后续过滤器校验）
                .anyRequest().authenticated()
                .and()
                // 开启表单登录并放行
                .formLogin().permitAll()
                .and()
                // 关闭CSRF防护，前后端分离/接口调用场景建议关闭
                .csrf().disable();

        // 添加 jwt 认证过滤器，在 username/password 过滤器之前执行
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        // 添加权限自动校验过滤器（在 jwt 解析后执行）
        http.addFilterAfter(authorizationFilter(), JwtAuthenticationFilter.class);

        return http.build();
    }
}
