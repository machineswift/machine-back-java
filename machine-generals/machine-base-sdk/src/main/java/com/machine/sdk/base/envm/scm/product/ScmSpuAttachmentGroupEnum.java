package com.machine.sdk.base.envm.scm.product;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SPU附件分组
 */
@Getter
@AllArgsConstructor
public enum ScmSpuAttachmentGroupEnum implements BaseEnum<ScmSpuAttachmentGroupEnum, String> {
    /** 主图 */
    MAIN_IMAGE("MAIN_IMAGE", "主图"),
    /** 滚动图 */
    SCROLL_IMAGE("SCROLL_IMAGE", "滚动图"),
    /** 详情图 */
    DETAIL_IMAGE("DETAIL_IMAGE", "详情图"),
    /** 主图视频 */
    MAIN_VIDEO("MAIN_VIDEO", "主图视频"),
    /** 详情视频 */
    DETAIL_VIDEO("DETAIL_VIDEO", "详情视频");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
