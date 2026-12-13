package com.machine.app.admin.data.supplier.controller.vo.request;

import com.machine.client.data.supplier.dto.DataSupplierCompanyContractInformationDto;
import com.machine.client.data.supplier.dto.DataSupplierCompanyFinancialInformationDto;
import com.machine.sdk.base.envm.data.supplier.DataSupplierBusinessCategoryEnum;
import com.machine.sdk.base.model.dto.base.AddressInfoDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema
@NoArgsConstructor
public class DataSupplierCompanyUpdateRequestVo {

    @NotBlank(message = "id不能为空")
    private String id;

    @NotBlank(message = "名称不能为空")
    @Schema(description = "名称")
    private String name;

    @NotNull(message = "供应商业务类别不能为空")
    @Schema(description = "供应商业务类别")
    private DataSupplierBusinessCategoryEnum businessCategory;

    @NotBlank(message = "联系人不能为空")
    @Schema(description = "联系人")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    @Schema(description = "联系电话")
    private String contactPhone;

    @NotNull(message = "通讯地址不能为空")
    @Schema(description = "通讯地址")
    private AddressInfoDto correspondenceAddress;

    @Schema(description = "财务信息")
    private DataSupplierCompanyFinancialInformationDto financialInformation;

    @Schema(description = "合同信息")
    private DataSupplierCompanyContractInformationDto contractInformation;
}
