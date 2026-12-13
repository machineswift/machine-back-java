package com.machine.app.admin.data.merchant.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.data.merchant.DataMerchantQualificationTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataMerchantQualificationDetailResponseVo {

    @Schema(description = "ID")
    private String id;

    @Schema(description = "商家ID")
    private String merchantId;

    @Schema(description = "资质类型")
    private DataMerchantQualificationTypeEnum type;

    @Schema(description = "证照名称")
    private String name;

    @Schema(description = "证件编号（部分资质无编号，可为空串）")
    private String certificateNo;

    @Schema(description = "证照附件ID")
    private String attachmentId;

    @Schema(description = "有效期起")
    private Long validFrom;

    @Schema(description = "有效期止")
    private Long validTo;

    @Schema(description = "状态")
    private StatusEnum status;

    @Schema(description = "排序，sort值大的排序靠前")
    private Long sort;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "创建人ID")
    private String createBy;

    @Schema(description = "创建人姓名")
    private String createName;

    @Schema(description = "创建时间（Unix 时间戳）")
    private Long createTime;

    @Schema(description = "操作人ID")
    private String updateBy;

    @Schema(description = "操作人姓名")
    private String updateName;

    @Schema(description = "更新时间（Unix 时间戳）")
    private Long updateTime;
}
