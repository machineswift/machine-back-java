package com.machine.sdk.base.envm.scm.product;

import com.machine.sdk.base.envm.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商品附件分组。
 * 分组划分参考淘宝/天猫、京东、抖音电商等平台的商品发布规范，以及 Shopify 的商品媒体类型：
 * 图片区分 1:1 主图、白底图、3:4 长图与详情图，视频区分主图视频与详情视频，
 * 审核所需文件区分质检报告、资质证书、品牌授权书与说明书。
 */
@Getter
@AllArgsConstructor
public enum ScmProductAttachmentGroupEnum implements BaseEnum<ScmProductAttachmentGroupEnum, String> {
    /** 主图，1:1，商品列表与详情页首图 */
    MAIN_IMAGE("MAIN_IMAGE", "主图"),
    /** 白底图，1:1，搜索、推荐等流量场景使用 */
    WHITE_BACKGROUND_IMAGE("WHITE_BACKGROUND_IMAGE", "白底图"),
    /** 3:4长图，推荐场景与视频封面使用 */
    LONG_IMAGE("LONG_IMAGE", "3:4长图"),
    /** 滚动图，主图轮播 */
    SCROLL_IMAGE("SCROLL_IMAGE", "滚动图"),
    /** 详情图，商品详情描述 */
    DETAIL_IMAGE("DETAIL_IMAGE", "详情图"),
    /** 主图视频 */
    MAIN_VIDEO("MAIN_VIDEO", "主图视频"),
    /** 详情视频 */
    DETAIL_VIDEO("DETAIL_VIDEO", "详情视频"),
    /** 质检报告，平台抽检与类目准入使用 */
    QUALITY_REPORT("QUALITY_REPORT", "质检报告"),
    /** 资质证书，如3C认证、生产许可证 */
    CERTIFICATE("CERTIFICATE", "资质证书"),
    /** 品牌授权书，品牌商品审核使用 */
    BRAND_AUTHORIZATION("BRAND_AUTHORIZATION", "品牌授权书"),
    /** 说明书/使用手册 */
    USER_MANUAL("USER_MANUAL", "说明书");

    private final String code;
    private final String message;

    @Override
    public String getName() {
        return this.name();
    }
}
