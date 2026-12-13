package com.machine.app.admin.data.merchant.business;

import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementCreateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementSetDefaultRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementUpdateRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.request.DataMerchantSettlementUpdateStatusRequestVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantSettlementDetailResponseVo;
import com.machine.app.admin.data.merchant.controller.vo.response.DataMerchantSettlementListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;

import java.util.List;

public interface IDataMerchantSettlementBusiness {

    String create(DataMerchantSettlementCreateRequestVo request);

    void delete(IdRequest request);

    void update(DataMerchantSettlementUpdateRequestVo request);

    void setDefault(DataMerchantSettlementSetDefaultRequestVo request);

    void updateStatus(DataMerchantSettlementUpdateStatusRequestVo request);

    DataMerchantSettlementDetailResponseVo detail(IdRequest request);

    List<DataMerchantSettlementListResponseVo> listByMerchantId(IdRequest request);
}
