package com.machine.app.admin.data.shop.controller.vo.response;

import com.machine.sdk.base.envm.data.certificate.DataCertificateStatusEnum;
import com.machine.sdk.base.model.dto.data.certificate.shop.DataShopFrontPhotoDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataShopFrontPhotoResponseVo {

    @Schema(description = "证件状态（CertificateStatusEnum）")
    private DataCertificateStatusEnum certificateStatus;

    @Schema(description = "门头照（临时:未审核）")
    private DataShopFrontPhotoDto temporaryShopFrontPhoto;

    @Schema(description = "门头照（永久:已审核）")
    private DataShopFrontPhotoDto permanentShopFrontPhoto;
}
