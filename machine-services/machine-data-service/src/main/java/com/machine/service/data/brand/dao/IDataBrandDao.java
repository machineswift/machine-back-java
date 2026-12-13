package com.machine.service.data.brand.dao;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.machine.client.data.brand.dto.input.DataBrandQueryChildrenInputDto;
import com.machine.client.data.brand.dto.input.DataBrandQueryPageInputDto;
import com.machine.sdk.base.envm.base.StatusEnum;
import com.machine.service.data.brand.dao.mapper.entity.DataBrandEntity;

import java.util.List;
import java.util.Set;

public interface IDataBrandDao {

    String insert(DataBrandEntity entity);

    int delete(String id);

    int update(DataBrandEntity updateEntity);

    int updateStatus(String id,
                     StatusEnum status);

    int updateLogoAttachmentId(String id,
                               String logoAttachmentId);

    int updateParent(String id,
                     String parentId);

    boolean exists(String id);

    boolean existsByParentId(String parentId);

    boolean existsEnabledByParentId(String parentId);

    DataBrandEntity getById(String id);

    DataBrandEntity getByName(String name);

    List<DataBrandEntity> selectAncestorList(String id);

    List<DataBrandEntity> selectByIdSet(Set<String> idSet);

    /**
     * keyset 游标翻页导出索引文档（按 id 升序）
     */
    List<DataBrandEntity> selectForIndex(String cursorId,
                                         int size);

    Set<String> selectHasChildrenIdSet(Set<String> idSet);

    Page<DataBrandEntity> selectPage(DataBrandQueryPageInputDto inputDto);

    Page<DataBrandEntity> selectChildrenPage(DataBrandQueryChildrenInputDto inputDto);
}
