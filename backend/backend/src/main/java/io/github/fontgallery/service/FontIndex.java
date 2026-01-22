package io.github.fontgallery.service;

import io.github.fontgallery.model.FontItem;
import io.github.fontgallery.util.FontMetaUtil;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Map;

/**
 * 内存索引：保存所有字体的元信息以及 id->文件路径映射。
 * <p>
 * 作用：API 查询无需每次扫描磁盘，提高响应速度。
 * <p>
 * rebuild() 流程（简化）：
 * <pre>
 * scan dir
 *   -> for each font file
 *       -> read meta (TTF/OTF)
 *       -> build FontItem
 *   -> replace old index
 * </pre>
 */
@Service
public class FontIndex {
    // id -> 文件路径
    private final Map<String, Path> idToPath = new java.util.concurrent.ConcurrentHashMap<>();
    // 字体列表（按 family 排序）
    private volatile java.util.List<FontItem> items = java.util.List.of();
    // 最近一次构建时间（ISO 字符串）
    private StringBuilder lastBuiltAt;

    /**
     * 返回全部字体列表。
     */
    public java.util.List<FontItem> all() {
        return items;
    }

    /**
     * 根据 id 找到对应的字体文件路径。
     */
    public Path pathOf(String id) {
        return idToPath.get(id);
    }

    /**
     * 当前索引中的字体数量。
     */
    public long count() {
        return items.size();
    }

    /**
     * 索引最后一次构建时间（如果未构建过则为 null）。
     */
    public String lastBuiltAt() {
        return lastBuiltAt == null ? null : lastBuiltAt.toString();
    }


    /**
     * 重新扫描目录并构建索引。
     * <p>
     * 注意：此方法是同步的，保证扫描完成后再替换旧索引。
     */
    public synchronized void rebuild(Path root) throws Exception {
        if (root == null || !java.nio.file.Files.isDirectory(root)) {
            idToPath.clear();
            items = java.util.List.of();
            lastBuiltAt = new StringBuilder(java.time.Instant.now().toString());
            return;
        }

        var newMap = new java.util.HashMap<String, Path>();
        var newList = new java.util.ArrayList<FontItem>();

        try (var s = java.nio.file.Files.walk(root)) {
            s.filter(java.nio.file.Files::isRegularFile)
                    .filter(p -> isFont(p.getFileName().toString()))
                    .forEach(p -> {
                        try {
                            String fileName = p.getFileName().toString();
                            String rel = root.relativize(p).toString().replace('\\', '/');
                            String id = sha1(rel);
                            String format = ext(fileName);

                            long size = java.nio.file.Files.size(p);
                            long lm = java.nio.file.Files.getLastModifiedTime(p).toMillis();

                            // MVP：family先用文件名；TTF/OTF 再尝试 FontBox 补全
                            String family = fileName.replaceFirst("\\.[^.]+$", "");
                            String subfamily = null, fullName = null;

                            if (format.equals("ttf") || format.equals("otf")) {
                                var meta = FontMetaUtil.readMeta(p).orElse(null);
                                if (meta != null) {
                                    if (meta.family() != null) family = meta.family();
                                    subfamily = meta.subfamily();
                                    fullName = meta.fullName();
                                }
                            }

                            // 将文件路径和可展示信息写入新索引
                            newMap.put(id, p.normalize());
                            newList.add(new FontItem(
                                    id, fileName, family, subfamily, fullName,
                                    format, size, lm, "/fonts/" + id
                            ));
                        } catch (Exception ignored) {
                            // 遇到损坏/无法读取的字体，直接跳过
                        }
                    });
        }

        // 用新的集合替换旧索引（减少并发读写冲突）
        newList.sort(java.util.Comparator.comparing(FontItem::family, String.CASE_INSENSITIVE_ORDER));
        idToPath.clear();
        idToPath.putAll(newMap);
        items = java.util.List.copyOf(newList);
        lastBuiltAt = new StringBuilder(java.time.Instant.now().toString());
    }

    /**
     * 判断是否是支持的字体类型。
     */
    private boolean isFont(String name) {
        String n = name.toLowerCase();
        return n.endsWith(".ttf") || n.endsWith(".otf") || n.endsWith(".woff") || n.endsWith(".woff2");
    }

    /**
     * 获取文件后缀（小写）。
     */
    private String ext(String name) {
        return name.substring(name.lastIndexOf('.') + 1).toLowerCase();
    }

    /**
     * 对相对路径做 SHA-1，用于生成稳定的字体 ID。
     */
    private String sha1(String s) {
        try {
            var md = java.security.MessageDigest.getInstance("SHA-1");
            var d = md.digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            var sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
