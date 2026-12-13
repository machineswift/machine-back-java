package com.machine.starter.search.bulk;

/**
 * 批量写入文档。
 *
 * @param id     文档主键
 * @param source 文档内容
 */
public record BulkDocument(String id,
                           Object source) {

    public BulkDocument {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("文档主键不能为空");
        }
        if (source == null) {
            throw new IllegalArgumentException("文档内容不能为空");
        }
    }

}
