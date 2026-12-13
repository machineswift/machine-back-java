package com.machine.client.data.merchant.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DataMerchantQualificationUpdateStatusInputDto {

    /**
     * ID
     */
    private String id;

    /**
     * 状态
     */
    private StatusEnum status;
}
