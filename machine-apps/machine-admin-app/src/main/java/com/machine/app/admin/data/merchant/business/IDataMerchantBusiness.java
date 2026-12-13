package com.machine.app.admin.data.merchant.business;

import com.machine.app.admin.data.merchant.controller.vo.request.*;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantDetailResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantExpandListResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantSimpleListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;

public interface IDataMerchantBusiness {

    String create(DataMerchantCreateRequestVo request);

    void update(DataMerchantUpdateRequestVo request);

    void updateStatus(DataMerchantUpdateStatusRequestVo request);

    DataMerchantDetailResponseVo detail(IdRequest request);

    PageResponse<DataMerchantSimpleListResponseVo> pageSimple(DataMerchantQueryPageRequestVo request);

    PageResponse<DataMerchantExpandListResponseVo> pageExpand(DataMerchantQueryPageRequestVo request);
}
