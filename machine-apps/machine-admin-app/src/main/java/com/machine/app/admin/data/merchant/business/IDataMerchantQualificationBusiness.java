package com.machine.app.admin.data.merchant.business;

import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantQualificationCreateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantQualificationUpdateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantQualificationUpdateStatusRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantQualificationDetailResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantQualificationListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;

import java.util.List;

public interface IDataMerchantQualificationBusiness {

    String create(DataMerchantQualificationCreateRequestVo request);

    void delete(IdRequest request);

    void update(DataMerchantQualificationUpdateRequestVo request);

    void updateStatus(DataMerchantQualificationUpdateStatusRequestVo request);

    DataMerchantQualificationDetailResponseVo detail(IdRequest request);

    List<DataMerchantQualificationListResponseVo> listByMerchantId(IdRequest request);
}
