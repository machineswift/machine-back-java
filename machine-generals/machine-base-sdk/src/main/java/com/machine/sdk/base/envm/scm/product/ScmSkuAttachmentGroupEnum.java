package com.machine.sdk.base.envm.scm.product;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SKU附件分组。
 */
@Getter
@AllArgsConstructor
public enum ScmSkuAttachmentGroupEnum implements BaseEnum<ScmSkuAttachmentGroupEnum, String> {
    /** 规格主图，选中该规格时替换商品主图 */
    MAIN_IMAGE("MAIN_IMAGE", "规格主图"),
    /** 规格详情图，该规格的差异细节、尺寸/安装示意图 */
    DETAIL_IMAGE("DETAIL_IMAGE", "规格详情图"),
    /** 规格书，该型号的技术参数表 */
    SPEC_SHEET("SPEC_SHEET", "规格书"),
    /** 认证证书，该型号的CE、3C等认证文件 */
    CERTIFICATE("CERTIFICATE", "认证证书"),
    /** 质检报告，该型号的出厂检验/抽检报告 */
    QUALITY_REPORT("QUALITY_REPORT", "质检报告"),
    /** 铭牌图，设备铭牌照片，用于核对型号与序列号 */
    NAME_PLATE("NAME_PLATE", "铭牌图");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
