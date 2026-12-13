package com.machine.app.iam.biam.user.controller.vo.response;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.biam.role.BIamRoleTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema
public class BIamUserRoleInfoResponse {

    @Schema(description = "角色ID")
    private String id;

    @Schema(description = "角色类型（RoleTypeEnum）")
    private BIamRoleTypeEnum type;

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "角色编码")
    private String code;

    @Schema(description = "状态（StatusEnum）")
    private StatusEnum status;

    @Schema(description = "排序")
    private Long sort;

    @Schema(description = "门店集合")
    private List<BusinessInfo> shopList;

    @Data
    @Schema
    @NoArgsConstructor
    public static class BusinessInfo {

        @Schema(description = "id")
        private String id;

        @Schema(description = "名称")
        private String name;

        @Schema(description = "编码")
        private String code;

        @Schema(description = "排序")
        private Long sort;
    }
}
