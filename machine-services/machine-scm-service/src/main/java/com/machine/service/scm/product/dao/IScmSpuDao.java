package com.machine.service.scm.product.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.machine.client.scm.product.dto.input.ScmSpuQueryPageInputDto;
import com.machine.service.scm.product.dao.mapper.entity.ScmSpuEntity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface IScmSpuDao {

    String insert(ScmSpuEntity entity);

    int deleteById(String id);

    int update(ScmSpuEntity entity);

    ScmSpuEntity getById(String id);

    List<ScmSpuEntity> listByIdSet(Collection<String> idSet);

    ScmSpuEntity getByCode(String code);

    long countByBrandIdAndName(String brandId, String name);

    ScmSpuEntity getByBrandIdAndName(String brandId, String name);

    List<ScmSpuEntity> listByCategoryId(String categoryId);

    /**
     * 按类目ID集合统计 SPU 数量（类目删除前的关联校验使用）
     */
    long countByCategoryIdIn(Collection<String> categoryIdSet);

    /**
     * 按品牌ID统计 SPU 数量（品牌配置删除前的关联校验使用）
     */
    long countByBrandId(String brandId);

    /**
     * 按系列ID统计 SPU 数量（系列删除前的关联校验使用）
     */
    long countBySeriesId(String seriesId);

    /**
     * 按类目ID集合查询 SPU ID（商品按类目过滤使用）
     */
    List<String> listIdByCategoryIdIn(Set<String> categoryIdSet);

    /**
     * 分页查询：categoryIdIn 为展开下级后的类目ID集合（为空表示不按类目集合过滤）
     */
    IPage<ScmSpuEntity> selectPage(ScmSpuQueryPageInputDto inputDto, Set<String> categoryIdIn);
}
