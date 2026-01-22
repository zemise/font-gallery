package io.github.fontgallery.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 层配置。
 * 目前仅用于配置 CORS，方便本地前端（Vite）访问后端 API。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * 开发环境：前端 Vite 默认是 http://localhost:5173
     * 生产环境：建议同域部署（nginx反代）就不需要 CORS
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 允许前端访问 REST API
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);

        // 允许前端直接请求字体文件
        registry.addMapping("/fonts/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
