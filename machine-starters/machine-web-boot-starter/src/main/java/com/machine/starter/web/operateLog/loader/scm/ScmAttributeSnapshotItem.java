package com.machine.starter.web.operateLog.loader.scm;

import lombok.Data;

/**
 * 属性关联快照项（属性/属性分组维度）。
 * <p>
 * 各业务只使用其中一部分字段，未使用的字段为 null，序列化时会被忽略。
 */
@Data
public class ScmAttributeSnapshotItem {

    private String attributeId;

    private String attributeCode;

    private String attributeName;

    private Boolean requiredFlag;

    private Boolean displayFlag;

    private Boolean searchableFlag;

    private Long sort;

    private String features;
}
