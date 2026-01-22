package io.github.fontgallery.api;

import io.github.fontgallery.model.FontItem;
import io.github.fontgallery.model.Paged;
import io.github.fontgallery.service.FontIndex;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字体列表 API。
 * <p>
 * 提供分页与关键词查询（按文件名/族名/完整名）。
 *
 * 请求流程（简化）：
 * <pre>
 * GET /api/fonts
 *   -> read query params
 *   -> filter in-memory list
 *   -> paginate and return
 * </pre>
 */
@RestController
@RequestMapping("/api/fonts")
public class FontApi {
    private final FontIndex index;

    public FontApi(FontIndex index) {
        this.index = index;
    }

    /**
     * 获取字体列表。
     *
     * @param page 页码，从 0 开始
     * @param size 每页数量
     * @param q    关键词（可选）
     */
    @GetMapping
    public Paged<FontItem> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "60") int size,
            @RequestParam(required = false) String q
    ) {
        var all = index.all();
        java.util.List<FontItem> filtered;

        // 简单关键词过滤
        if (q == null || q.isBlank()) filtered = all;
        else {
            String qq = q.toLowerCase();
            filtered = all.stream().filter(it ->
                    it.fileName().toLowerCase().contains(qq) ||
                            it.family().toLowerCase().contains(qq) ||
                            (it.fullName() != null && it.fullName().toLowerCase().contains(qq))
            ).toList();
        }

        // 计算分页范围，避免越界
        int from = Math.min(page * size, filtered.size());
        int to = Math.min(from + size, filtered.size());
        return new Paged<>(filtered.size(), page, size, filtered.subList(from, to));
    }
}
