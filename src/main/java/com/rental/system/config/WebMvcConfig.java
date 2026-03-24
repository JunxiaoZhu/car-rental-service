package com.rental.system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 本地图片物理存储路径，通过 my-config.image-url 配置
     */
    @Value("${my-config.image-url}")
    private String imagePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保路径以 / 结尾
        String baseDir = imagePath;
        if (!baseDir.endsWith("/") && !baseDir.endsWith("\\")) {
            baseDir = baseDir + "/";
        }

        // 将 /image/** 映射到配置的本地目录
        registry.addResourceHandler("/image/**")
                .addResourceLocations("file:" + baseDir);
    }
}

