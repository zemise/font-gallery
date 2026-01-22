package io.github.fontgallery.service;

import io.github.fontgallery.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 负责确定字体目录的真实路径。
 * <p>
 * 优先读取配置 app.fonts.dir；
 * 如果未配置或无效，则尝试从当前工作目录推断。
 */
@Component
public class FontDirResolver {
    private static final Logger log = LoggerFactory.getLogger(FontDirResolver.class);

    private final AppProperties props;

    public FontDirResolver(AppProperties props) {
        this.props = props;
    }

    /**
     * 返回可用的字体目录，找不到则返回 null。
     */
    public Path resolve() {
        String configured = props.getDir();
        if (configured != null && !configured.isBlank()) {
            Path path = Path.of(configured);
            if (Files.isDirectory(path)) return path.toAbsolutePath().normalize();
            log.warn("Configured font dir not found: {}", path);
        }

        // 根据运行目录尝试推断：backend/backend/ -> ../font
        Path cwd = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        List<Path> candidates = List.of(
                cwd.resolve("font"),
                cwd.resolve("../font"),
                cwd.resolve("../../font")
        );

        for (Path candidate : candidates) {
            if (Files.isDirectory(candidate)) return candidate.normalize();
        }

        log.warn("No font directory found. Set app.fonts.dir in application.yml or via env.");
        return null;
    }
}
