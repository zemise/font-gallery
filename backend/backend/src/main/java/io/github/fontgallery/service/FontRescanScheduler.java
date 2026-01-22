package io.github.fontgallery.service;

import io.github.fontgallery.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时重扫字体目录。
 * <p>
 * 只有当 app.fonts.rescanIntervalMinutes > 0 时才会启用该组件。
 */
@Component
@ConditionalOnExpression("${app.fonts.rescanIntervalMinutes:0} > 0")
public class FontRescanScheduler {
    private static final Logger log = LoggerFactory.getLogger(FontRescanScheduler.class);

    private final FontIndex index;
    private final FontDirResolver dirResolver;
    private final AppProperties props;

    public FontRescanScheduler(FontIndex index, FontDirResolver dirResolver, AppProperties props) {
        this.index = index;
        this.dirResolver = dirResolver;
        this.props = props;
    }

    /**
     * 按配置的分钟数定时执行重扫。
     * fixedDelay 会在上一次执行完成后再等待指定时间。
     */
    @Scheduled(fixedDelayString = "#{@appProperties.rescanIntervalMinutes * 60 * 1000L}")
    public void rescanIfEnabled() throws Exception {
        var root = dirResolver.resolve();
        if (root == null) {
            log.warn("Skipping scheduled rescan: no valid font directory.");
            return;
        }

        // 重新扫描目录并刷新内存索引。
        index.rebuild(root);
    }
}
