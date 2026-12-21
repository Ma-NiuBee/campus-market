package com.example.campusmarket.common;

import org.springframework.data.domain.Page;

import java.util.List;

/** 分页返回结构，page 从 1 开始，便于前端分页器直接使用。 */
public record PageResult<T>(List<T> content, long totalElements, int totalPages, int page, int size) {

    public static <T> PageResult<T> of(Page<T> p) {
        return new PageResult<>(p.getContent(), p.getTotalElements(), p.getTotalPages(), p.getNumber() + 1, p.getSize());
    }
}
