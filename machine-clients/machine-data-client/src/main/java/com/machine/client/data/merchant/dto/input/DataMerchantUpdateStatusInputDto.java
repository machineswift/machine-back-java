package com.machine.client.data.merchant.dto.input;

import com.machine.sdk.base.envm.base.StatusEnum;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DataMerchantUpdateStatusInputDto {

    /**
     * ID
     */
    private String id;

    /**
     * 平台状态
     */
    private StatusEnum status;
}
