package com.work1.backend.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回体。
 * <p>
 * 刻意不让 PageHelper 的 PageInfo 暴露到 Controller 层：
 * 前端只依赖这里的字段，将来换分页实现（手写 LIMIT 等）不影响接口契约。
 */
@Data
public class PageResult<T> implements Serializable {

    /** 当前页数据 */
    private List<T> list;

    /** 总条数 */
    private long total;

    /** 当前页码，从 1 开始 */
    private int page;

    /** 每页条数 */
    private int size;

    /** 总页数 */
    private int pages;

    public static <T> PageResult<T> of(List<T> list, long total, int page, int size) {
        PageResult<T> result = new PageResult<>();
        result.setList(list);
        result.setTotal(total);
        result.setPage(page);
        result.setSize(size);
        result.setPages(size <= 0 ? 0 : (int) ((total + size - 1) / size));
        return result;
    }
}
