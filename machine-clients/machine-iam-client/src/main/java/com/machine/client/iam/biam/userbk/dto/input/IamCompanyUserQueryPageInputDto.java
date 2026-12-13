package com.machine.client.iam.biam.userbk.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.model.request.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class IamCompanyUserQueryPageInputDto extends PageRequest {

    @Schema(description = "用户ID集合")
    private Set<String> userIdSet;

    @Schema(description = "用户ID集合（不存在）")
    private Set<String> notUserIdSet;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "系统账号(用户名)")
    private String username;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "更新开始时间")
    private Long updateStartTime;

    @Schema(description = "更新结束时间")
    private Long updateEndTime;

    @Schema(description = "创建开始时间")
    private Long createStartTime;

    @Schema(description = "创建结束时间")
    private Long createEndTime;

}
