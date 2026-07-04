package com.myfirst.boot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 *主程序类
 * @SpringBootApplication注解是一个组合注解，包含了以下三个注解：
 * @Configuration：表示该类是一个配置类，可以定义Bean。
 * @EnableAutoConfiguration：启用Spring Boot的自动配置功能，根据类路径中的依赖自动配置Spring应用。
 * @ComponentScan：启用组件扫描，默认扫描当前包及其子包中的组件、配置和服务。
 * 通过使用@SpringBootApplication注解，我们可以简化Spring Boot应用的配置和启动过程，使得开发者能够更快速地构建和部署Spring Boot应用。
 */
@SpringBootApplication
@MapperScan("com.myfirst.boot.mapper")
public class MainApplication {
    public static void main(String[] args) {
        SpringApplication.run(MainApplication.class, args);
    }
}
