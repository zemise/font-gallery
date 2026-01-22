package io.github.fontgallery.service;


import io.github.fontgallery.util.FontMetaUtil;
import io.github.fontgallery.util.HashUtil;
import io.github.fontgallery.util.MimeUtil;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

/**
 * 扫描字体目录并生成可用的 FontItem（含 relPath）
 * 说明：
 * - id = sha1(相对路径) 稳定可用于收藏/对比
 * - family MVP 可用文件名；TTF/OTF 尝试 FontBox 补全
 * - woff/woff2 暂不解析元数据（仍可预览）
 *
 * 扫描流程（简化）：
 * <pre>
 * walk root
 *   -> filter font files
 *   -> parse meta (ttf/otf)
 *   -> emit FontItem
 * </pre>
 */
@Service
public class FontScanner {

    public static final Set<String> SUPPORTED_EXTS =
            Set.of("ttf", "otf", "woff", "woff2");

    public record FontItem(
            String id,
            String fileName,
            String family,
            String subfamily,
            String fullName,
            String postScriptName,
            String format,
            long sizeBytes,
            long lastModified,
            String url,      // /fonts/{id}
            String relPath   // 相对 fonts.dir 的路径，用于反查 Path
    ) {}

    /**
     * 扫描目录，返回字体列表。
     * @param root 字体根目录
     */
    public List<FontItem> scan(Path root) throws Exception {
        if (root == null || !Files.isDirectory(root)) return List.of();

        List<FontItem> out = new ArrayList<>();

        try (Stream<Path> s = Files.walk(root)) {
            s.filter(Files::isRegularFile)
             .filter(p -> isSupported(p.getFileName().toString()))
             .forEach(p -> {
                 try {
                     out.add(toItem(root, p));
                 } catch (Exception ignored) {
                     // 扫描时遇到损坏字体/权限问题，直接跳过
                 }
             });
        }

        out.sort(Comparator.comparing(FontItem::family, String.CASE_INSENSITIVE_ORDER));
        return out;
    }

    /**
     * 判断后缀是否支持。
     */
    private boolean isSupported(String fileName) {
        String ext = MimeUtil.extLower(fileName);
        return SUPPORTED_EXTS.contains(ext);
    }

    /**
     * 把单个字体文件转换为 FontItem。
     */
    private FontItem toItem(Path root, Path file) throws Exception {
        String fileName = file.getFileName().toString();
        String format = MimeUtil.extLower(fileName);

        String relPath = root.relativize(file).toString().replace('\\', '/');
        String id = HashUtil.sha1Hex(relPath);

        long size = Files.size(file);
        long lm = Files.getLastModifiedTime(file).toMillis();

        // MVP：family 先用去后缀文件名
        String family = fileName.replaceFirst("\\.[^.]+$", "");
        String subfamily = null;
        String fullName = null;
        String psName = null;

        // 尝试补全 TTF/OTF 元数据
        if ("ttf".equals(format) || "otf".equals(format)) {
            var metaOpt = FontMetaUtil.readMeta(file);
            if (metaOpt.isPresent()) {
                var meta = metaOpt.get();
                if (meta.family() != null) family = meta.family();
                subfamily = meta.subfamily();
                fullName = meta.fullName();
                psName = meta.postScriptName();
            }
        }

        // url 对应字体下载接口
        return new FontItem(
                id,
                fileName,
                family,
                subfamily,
                fullName,
                psName,
                format,
                size,
                lm,
                "/fonts/" + id,
                relPath
        );
    }
}
