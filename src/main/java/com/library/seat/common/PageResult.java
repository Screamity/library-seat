package com.library.seat.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

/**
 * 模板用的精简分页对象
 */
@Data
public class PageResult<T> {

    private List<T> records;
    private long total;
    private long current;
    private long pages;
    private long size;

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(page.getRecords());
        result.setTotal(page.getTotal());
        result.setCurrent(page.getCurrent());
        result.setPages(page.getPages());
        result.setSize(page.getSize());
        return result;
    }

    public boolean isHasPrev() {
        return current > 1;
    }

    public boolean isHasNext() {
        return current < pages;
    }
}
