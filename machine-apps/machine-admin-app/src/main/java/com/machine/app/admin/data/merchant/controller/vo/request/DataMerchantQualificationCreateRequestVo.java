package com.machine.app.admin.data.merchant.controller.vo.request;

import com.machine.sdk.base.envm.data.merchant.DataMerchantQualificationTypeEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataMerchantQualificationCreateRequestVo {

    @NotBlank(message = "商家ID不能为空")
    @Schema(description = "商家ID")
    private String merchantId;

    @NotNull(message = "资质类型不能为空")
    @Schema(description = "资质类型")
    private DataMerchantQualificationTypeEnum type;

    @NotBlank(message = "证照名称不能为空")
    @Schema(description = "证照名称")
    private String name;

    @Schema(description = "证件编号（部分资质无编号，可为空串）")
    private String certificateNo;

    @NotBlank(message = "证照附件ID不能为空")
    @Schema(description = "证照附件ID")
    private String attachmentId;

    @Schema(description = "有效期起")
    private Long validFrom;

    @Schema(description = "有效期止")
    private Long validTo;

    @Schema(description = "排序，sort值大的排序靠前")
    private Long sort;

    @Schema(description = "描述")
    private String description;
}
