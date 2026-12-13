package com.machine.starter.web.operateLog.loader.scm;

import lombok.Data;

/**
 * 后台分类关联快照项。
 * <p>
 * 各业务只使用其中一部分字段，未使用的字段为 null，序列化时会被忽略。
 */
@Data
public class ScmBackCategorySnapshotItem {

    private String backCategoryId;

    private String backCategoryCode;

    private String backCategoryName;

    private Boolean requiredFlag;

    private Boolean displayFlag;

    private Boolean searchableFlag;

    private Boolean recommendFlag;

    private Long sort;

    private String features;
}
