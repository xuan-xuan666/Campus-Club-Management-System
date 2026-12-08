package com.work1.backend.common;

/**
 * 分页参数归一化。
 * <p>
 * 不信任前端传来的值：页码小于 1 当第 1 页，每页条数限制在 1~100，
 * 避免有人传 size=999999 把整库拉出来。
 */
public final class PageParams {

    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 100;

    private PageParams() {
    }

    public static int page(Integer page) {
        return (page == null || page < 1) ? 1 : page;
    }

    public static int size(Integer size) {
        if (size == null || size < 1) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }
}
