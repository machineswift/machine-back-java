package com.machine.client.scm.product.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.sdk.base.model.request.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ScmSkuQueryPageInputDto extends PageRequest {

    private Set<String> productIdSet;

    private String code;

    private String name;

    private String barcode;

    private StatusEnum status;

    private Long createStartTime;

    private Long createEndTime;
}
