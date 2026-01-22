package io.github.fontgallery.api;

import io.github.fontgallery.service.FontIndex;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字体文件下载接口。
 * <p>
 * 使用 /fonts/{id} 访问具体字体文件。
 *
 * 请求流程（简化）：
 * <pre>
 * GET /fonts/{id}
 *   -> lookup id in index
 *   -> stream file with content-type
 * </pre>
 */
@RestController
public class FontFileApi {
    private final FontIndex index;

    public FontFileApi(FontIndex index) {
        this.index = index;
    }

    /**
     * 根据字体 ID 返回具体文件内容。
     */
    @GetMapping("/fonts/{id}")
    public ResponseEntity<Resource> get(@PathVariable String id) throws Exception {
        var p = index.pathOf(id);
        if (p == null || !java.nio.file.Files.exists(p)) return ResponseEntity.notFound().build();

        var res = new org.springframework.core.io.UrlResource(p.toUri());
        String ct = contentType(p.getFileName().toString());

        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType(ct))
                .cacheControl(org.springframework.http.CacheControl.maxAge(java.time.Duration.ofDays(30)))
                .body(res);
    }

    /**
     * 根据扩展名设置 Content-Type，方便浏览器正确加载字体。
     */
    private String contentType(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".ttf")) return "font/ttf";
        if (n.endsWith(".otf")) return "font/otf";
        if (n.endsWith(".woff")) return "font/woff";
        if (n.endsWith(".woff2")) return "font/woff2";
        return "application/octet-stream";
    }
}
