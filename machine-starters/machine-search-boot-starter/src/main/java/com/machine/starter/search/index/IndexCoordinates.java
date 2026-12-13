package com.machine.starter.search.index;

/**
 * 一次操作的目标索引（通常是读写别名）。
 */
public record IndexCoordinates(String index) {

    public IndexCoordinates {
        if (index == null || index.isBlank()) {
            throw new IllegalArgumentException("索引名不能为空");
        }
    }

    public static IndexCoordinates of(String index) {
        return new IndexCoordinates(index);
    }

}
