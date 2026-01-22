package io.github.fontgallery.api;

import io.github.fontgallery.config.AppProperties;
import io.github.fontgallery.service.FontIndex;
import io.github.fontgallery.service.FontDirResolver;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

/**
 * 管理接口（MVP 可选，但对上千字体目录经常增删很有用）
 * - POST /api/admin/rescan  手动触发重扫
 * - GET  /api/admin/status  查看索引状态（数量/最后更新时间）
 *
 * 请求流程（简化）：
 * <pre>
 * POST /api/admin/rescan -> resolve dir -> rebuild index
 * GET  /api/admin/status -> read index stats
 * </pre>
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final FontIndex fontIndex;
    private final AppProperties props;
    private final FontDirResolver dirResolver;

    public AdminController(FontIndex fontIndex, AppProperties props, FontDirResolver dirResolver) {
        this.fontIndex = fontIndex;
        this.props = props;
        this.dirResolver = dirResolver;
    }

    /**
     * 手动触发字体目录重扫。
     */
    @PostMapping("/rescan")
    public ResponseEntity<?> rescan() throws Exception {
        var root = dirResolver.resolve();
        if (root == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "message", "font directory not found",
                    "dir", props.getDir()
            ));
        }

        fontIndex.rebuild(root);
        return ResponseEntity.ok(Map.of(
                "ok", true,
                "message", "rescanned",
                "count", fontIndex.count(),
                "at", Instant.now().toString()
        ));
    }

    /**
     * 返回当前索引状态（数量和最后更新时间）。
     */
    @GetMapping("/status")
    public ResponseEntity<?> status() {
        return ResponseEntity.ok(Map.of(
                "ok", true,
                "dir", props.getDir(),
                "count", fontIndex.count(),
                "lastBuiltAt", fontIndex.lastBuiltAt()
        ));
    }
}
