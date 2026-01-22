package io.github.fontgallery.model;

/**
 * 字体列表项（用于 API 返回）。
 * <p>
 * 这个模型只包含前端展示需要的字段，
 * 不直接暴露本地绝对路径（更安全）。
 */
public record FontItem(
        String id,           // 唯一 ID（由相对路径 hash 得到）
        String fileName,     // 文件名（如：Arial.ttf）
        String family,       // 字体族名称（可来自元数据或文件名）
        String subfamily,    // 子族名称（Regular/Bold 等）
        String fullName,     // 完整名称（部分字体有）
        String format,       // 文件格式（ttf/otf/woff/woff2）
        long sizeBytes,      // 文件大小
        long lastModified,   // 最后修改时间（毫秒）
        String url           // 字体访问 URL（/fonts/{id}）
) {
}
