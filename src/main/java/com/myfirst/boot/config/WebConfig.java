package com.myfirst.boot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // 读取yml上传路径
    @Value("${upload.local-path}")
    private String localPath;

    @Value("${upload.prefix}")
    private String prefix;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 访问地址：http://localhost:25085/upload/xxx.jpg
        registry.addResourceHandler(prefix + "/**")
                .addResourceLocations("file:" + localPath);
    }
}