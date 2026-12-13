package com.machine.client.scm.product.dto.output;

import com.machine.client.scm.product.dto.ScmAttributeValueItemDto;
import com.machine.client.scm.product.dto.ScmMediaItemDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.envm.pce.PceAuditStatusEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScmSpuDetailOutputDto {

    private String id;

    private String categoryId;

    private String brandId;

    private String seriesId;

    private String code;

    private String name;

    private StatusEnum status;

    private PceAuditStatusEnum auditStatus;

    private Long sort;

    private List<ScmAttributeValueItemDto> attributeValueList;

    private List<ScmMediaItemDto> mediaList;

    private String features;

    private String createBy;

    private Long createTime;

    private String updateBy;

    private Long updateTime;
}
