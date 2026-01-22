package io.github.fontgallery.util;

import java.util.Locale;

/**
 * 与文件扩展名相关的工具。
 */
public final class MimeUtil {

    private MimeUtil() {}

    /**
     * 根据文件名推断字体的 Content-Type。
     */
    public static String fontContentType(String fileName) {
        String n = fileName.toLowerCase(Locale.ROOT);
        if (n.endsWith(".ttf"))  return "font/ttf";
        if (n.endsWith(".otf"))  return "font/otf";
        if (n.endsWith(".woff")) return "font/woff";
        if (n.endsWith(".woff2"))return "font/woff2";
        return "application/octet-stream";
    }

    /**
     * 获取后缀名（小写），没有后缀返回空字符串。
     */
    public static String extLower(String fileName) {
        int i = fileName.lastIndexOf('.');
        if (i < 0 || i == fileName.length() - 1) return "";
        return fileName.substring(i + 1).toLowerCase(Locale.ROOT);
    }
}
