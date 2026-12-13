package com.machine.app.admin.scm.product.controller.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmSkuUpdateMediaRequestVo {

    @NotBlank(message = "SKU ID不能为空")
    @Size(max = 32, message = "SKU ID长度不能超过32")
    @Schema(description = "SKU ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String skuId;

    @Schema(description = "规格主图临时文件id集合")
    private List<String> mainImageFileIdList;

    @Schema(description = "规格详情图临时文件id集合")
    private List<String> detailImageFileIdList;

    @Schema(description = "规格书临时文件id集合")
    private List<String> specSheetFileIdList;

    @Schema(description = "认证证书临时文件id集合")
    private List<String> certificateFileIdList;

    @Schema(description = "质检报告临时文件id集合")
    private List<String> qualityReportFileIdList;

    @Schema(description = "铭牌图临时文件id集合")
    private List<String> namePlateFileIdList;
}
