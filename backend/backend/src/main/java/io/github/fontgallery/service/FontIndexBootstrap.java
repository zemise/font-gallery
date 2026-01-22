package io.github.fontgallery.service;

import io.github.fontgallery.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 启动时构建字体索引。
 * <p>
 * 说明：索引是内存中的列表和 id->文件路径映射，
 * 用于快速查询与下载。
 * <p>
 * 启动流程（简化）：
 * <pre>
 * App start
 *   -> resolve font dir
 *   -> scan files
 *   -> build in-memory index
 * </pre>
 */
@Component
public class FontIndexBootstrap implements org.springframework.boot.CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(FontIndexBootstrap.class);
    private final FontIndex index;
    private final AppProperties props;
    private final FontDirResolver dirResolver;

    public FontIndexBootstrap(FontIndex index, AppProperties props, FontDirResolver dirResolver) {
        this.index = index;
        this.props = props;
        this.dirResolver = dirResolver;
    }

    @Override
    public void run(String... args) throws Exception {
        // 若配置关闭启动扫描，则直接跳过。
        if (!props.isScanOnStartup()) {
            log.info("Font scan on startup disabled.");
            return;
        }

        var root = dirResolver.resolve();
        if (root == null) {
            log.warn("Skipping font scan: no valid font directory.");
            return;
        }

        // 构建索引，供 API 查询与字体下载使用。
        index.rebuild(root);
    }
}
