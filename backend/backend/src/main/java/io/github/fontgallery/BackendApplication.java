package io.github.fontgallery;

import io.github.fontgallery.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Spring Boot 启动入口。
 * <p>
 * 作用：
 * - 自动扫描组件（Controller/Service/Component）。
 * - 读取 application.yml 里的配置并注入到 AppProperties。
 * - 启用定时任务（用于定时扫描字体目录）。
 */
@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
@EnableScheduling
public class BackendApplication {

    /**
     * 程序主入口。直接运行该方法即可启动后端服务。
     */
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }

}
