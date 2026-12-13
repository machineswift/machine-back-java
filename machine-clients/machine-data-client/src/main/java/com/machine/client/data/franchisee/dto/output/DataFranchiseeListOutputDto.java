package com.machine.client.data.franchisee.dto.output;

import com.machine.sdk.base.envm.data.certificate.DataCertificateTypeEnum;
import com.machine.sdk.base.envm.data.employee.DataEducationalQualificationEnum;
import com.machine.sdk.base.envm.data.franchisee.DataFranchiseeEntityTypeEnum;
import com.machine.sdk.base.envm.data.employee.DataWorkExperienceTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Schema
@NoArgsConstructor
public class DataFranchiseeListOutputDto {

    @Schema(description = "加盟商ID")
    private String id;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "加盟商编码")
    private String code;

    @Schema(description = "主体类型（FranchiseeEntityTypeEnum）")
    private DataFranchiseeEntityTypeEnum entityType;

    @Schema(description = "证件类型（CertificateTypeEnum）")
    private DataCertificateTypeEnum certificateType;

    @Schema(description = "证件号码")
    private String certificateNumber;

    @Schema(description = "学历（EducationalQualificationEnum）")
    private DataEducationalQualificationEnum educationalQualification;

    @Schema(description = "工作经验类型（WorkExperienceTypeEnum）")
    private DataWorkExperienceTypeEnum workExperienceType;

    @Schema(description = "工作经验值")
    private String workExperienceValue;

    @Schema(description = "个人资产")
    private BigDecimal personalAssets;

    @Schema(description = "加盟日期")
    private Long franchiseDate;

    @Schema(description = "一级进线渠道")
    private String incomingChannelFirst;

    @Schema(description = "二级进线渠道")
    private String incomingChannelSecond;

    @Schema(description = "三级进线渠道")
    private String incomingChannelThird;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "创建时间（Unix 时间戳）")
    private Long createTime;

    @Schema(description = "创建人 ID")
    private String createBy;

    @Schema(description = "更新时间（Unix 时间戳）")
    private Long updateTime;

    @Schema(description = "修改人 ID")
    private String updateBy;

}
