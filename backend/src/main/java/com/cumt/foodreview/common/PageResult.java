package com.cumt.foodreview.common;

import com.github.pagehelper.PageInfo;

import java.io.Serializable;
import java.util.List;

public record PageResult<T>(long total, int page, int size, List<T> list) implements Serializable {

    public static <T> PageResult<T> of(PageInfo<T> info, int page, int size) {
        return new PageResult<>(info.getTotal(), page, size, info.getList());
    }

    public static <T> PageResult<T> of(long total, int page, int size, List<T> list) {
        return new PageResult<>(total, page, size, list);
    }
}
