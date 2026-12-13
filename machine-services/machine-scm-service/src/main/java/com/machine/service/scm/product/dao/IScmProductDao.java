package com.machine.service.scm.product.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.product.dto.input.ScmProductQueryPageInputDto;
import com.machine.service.scm.product.dao.mapper.entity.ScmProductEntity;

import java.util.List;
import java.util.Set;

public interface IScmProductDao {

    String insert(ScmProductEntity entity);

    int deleteById(String id);

    int update(ScmProductEntity entity);

    /**
     * 单独更新运费模板（支持置空，取消关联后使用商家默认模板）
     */
    int updateFreightTemplateId(String id, String freightTemplateId);

    ScmProductEntity getById(String id);

    ScmProductEntity getBySpuIdAndMerchantId(String spuId, String merchantId);

    ScmProductEntity getByMerchantIdAndCode(String merchantId, String code);

    long countByMerchantIdAndCode(String merchantId, String code);

    long countBySpuId(String spuId);

    /**
     * 按运费模板ID统计商品数量（运费模板删除前的关联校验使用）
     */
    long countByFreightTemplateId(String freightTemplateId);

    List<ScmProductEntity> listByMerchantId(String merchantId);

    List<ScmProductEntity> listByIdSet(Set<String> idSet);

    /**
     * 分页查询：spuIdIn 为按类目/品牌过滤后的 SPU ID 集合（为空表示不按 SPU 集合过滤）
     */
    IPage<ScmProductEntity> selectPage(ScmProductQueryPageInputDto inputDto, Set<String> spuIdIn);
}
