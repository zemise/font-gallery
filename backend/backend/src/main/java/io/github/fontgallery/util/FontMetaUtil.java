package io.github.fontgallery.util;

import org.apache.fontbox.ttf.NameRecord;
import org.apache.fontbox.ttf.NamingTable;
import org.apache.fontbox.ttf.OTFParser;
import org.apache.fontbox.ttf.TTFParser;
import org.apache.fontbox.ttf.TrueTypeFont;
import org.apache.pdfbox.io.RandomAccessReadBufferedFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;

/**
 * 读取字体文件（TTF/OTF）的元数据。
 * <p>
 * 依赖 Apache FontBox，主要从 Name 表里提取名字信息。
 */
public final class FontMetaUtil {

    private FontMetaUtil() {}

    // Name 表常用字段的 ID（遵循 OpenType 规范）
    private static final int NAME_FONT_FAMILY = 1;
    private static final int NAME_FONT_SUBFAMILY = 2;
    private static final int NAME_FULL_NAME = 4;
    private static final int NAME_POSTSCRIPT = 6;

    /**
     * 字体元信息结构体。
     */
    public record Meta(String family, String subfamily, String fullName, String postScriptName) {}

    /**
     * 读取字体元数据。
     * @param path 字体文件路径
     * @return 如果读取成功返回元数据，否则返回 empty
     */
    public static Optional<Meta> readMeta(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!(name.endsWith(".ttf") || name.endsWith(".otf"))) return Optional.empty();

        TrueTypeFont font = null;
        try (var read = new RandomAccessReadBufferedFile(path.toFile())) {
            // FontBox 需要 RandomAccessRead 来解析字体文件
            if (name.endsWith(".otf")) {
                font = new OTFParser().parse(read);
            } else {
                font = new TTFParser().parse(read);
            }

            NamingTable naming = font.getNaming();
            if (naming == null) return Optional.empty();

            // 依次读取常见的 Name 记录
            String family = bestName(naming, NAME_FONT_FAMILY).orElse(null);
            String subfamily = bestName(naming, NAME_FONT_SUBFAMILY).orElse(null);
            String fullName = bestName(naming, NAME_FULL_NAME).orElse(null);
            String psName = bestName(naming, NAME_POSTSCRIPT).orElse(null);

            // 有些字体 family 为空但 fullName 有值：简单兜底切分
            if ((family == null || family.isBlank()) && fullName != null && !fullName.isBlank()) {
                family = fullName;
            }

            return Optional.of(new Meta(
                    blankToNull(family),
                    blankToNull(subfamily),
                    blankToNull(fullName),
                    blankToNull(psName)
            ));
        } catch (Exception e) {
            return Optional.empty();
        } finally {
            if (font != null) {
                try { font.close(); } catch (Exception ignored) {}
            }
        }
    }

    /**
     * 选择“更靠谱”的 NameRecord：
     * 1) Windows + 英文(0x0409)
     * 2) Unicode 平台
     * 3) 其他平台里第一个非空
     */
    private static Optional<String> bestName(NamingTable naming, int nameId) {
        var records = naming.getNameRecords();
        if (records == null || records.isEmpty()) return Optional.empty();

        // 评分：越小越优先
        Comparator<NameRecord> score = Comparator.comparingInt(r -> rank(r, nameId));
        return records.stream()
                .filter(r -> r.getNameId() == nameId)
                .sorted(score)
                .map(r -> safeGetName(naming, r, nameId))
                .filter(s -> s != null && !s.isBlank())
                .findFirst();
    }

    private static int rank(NameRecord r, int nameId) {
        // Windows platformId=3, languageId=0x0409(English US)
        if (r.getPlatformId() == NameRecord.PLATFORM_WINDOWS && r.getLanguageId() == 0x0409) return 0;
        // Unicode platformId=0
        if (r.getPlatformId() == NameRecord.PLATFORM_UNICODE) return 1;
        // 其他
        return 2;
    }

    /**
     * 安全读取 Name 表中的字符串，读取失败返回 null。
     */
    private static String safeGetName(NamingTable naming, NameRecord r, int nameId) {
        try {
            return naming.getName(r.getPlatformId(), r.getPlatformEncodingId(), r.getLanguageId(), nameId);
        } catch (Exception e) {
            return null;
        }
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
