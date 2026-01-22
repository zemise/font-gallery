package io.github.fontgallery.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Hash 相关工具。
 */
public final class HashUtil {

    private HashUtil() {}

    /**
     * 计算字符串的 SHA-1 十六进制值。
     * 这里用于生成稳定的字体 ID。
     */
    public static String sha1Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-1 not available", e);
        }
    }
}
