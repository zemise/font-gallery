package io.github.fontgallery.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 读取 application.yml 中 app.fonts.* 的配置。
 * <p>
 * 新手提示：Spring 会自动把配置项绑定到同名字段上，
 * 例如 app.fonts.dir -> dir。
 */
@ConfigurationProperties(prefix = "app.fonts")
public class AppProperties {

    /**
     * 字体根目录（本地文件夹绝对路径）
     * 例：/Users/you/fonts  或  D:/fonts
     */
    private String dir;

    /**
     * 是否启动时扫描建索引。
     * true：应用启动后会自动扫描字体目录。
     */
    private boolean scanOnStartup = true;

    /**
     * 定时重扫间隔（分钟）
     * 0 表示不定时重扫（仅启动时扫一次，或通过手动接口触发）
     */
    private int rescanIntervalMinutes = 0;

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }

    public boolean isScanOnStartup() {
        return scanOnStartup;
    }

    public void setScanOnStartup(boolean scanOnStartup) {
        this.scanOnStartup = scanOnStartup;
    }

    public int getRescanIntervalMinutes() {
        return rescanIntervalMinutes;
    }

    public void setRescanIntervalMinutes(int rescanIntervalMinutes) {
        this.rescanIntervalMinutes = rescanIntervalMinutes;
    }
}
