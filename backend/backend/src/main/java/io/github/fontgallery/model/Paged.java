package io.github.fontgallery.model;

/**
 * 通用分页返回结构。
 *
 * @param total 总数量（过滤后）
 * @param page  当前页，从 0 开始
 * @param size  每页数量
 * @param items 当前页数据
 */
public record Paged<T>(long total, int page, int size, java.util.List<T> items) {
}
