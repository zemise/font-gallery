package io.github.fontgallery;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 最基础的 Spring Boot 启动测试。
 * 目的：验证上下文能正常加载。
 */
@SpringBootTest
class BackendApplicationTests {

    /**
     * 若上下文启动失败，该测试会直接失败。
     */
    @Test
    void contextLoads() {
    }

}
