package com.machine.service.scm.attribute.service;

import com.machine.client.scm.attribute.dto.input.ScmAttributeValueBatchAddBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueBatchRemoveBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueCreateInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueQueryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueQueryLeafBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateCodeInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateStatusInputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueDetailOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueListOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueSimpleListOutputDto;
import com.machine.sdk.base.model.request.IdRequest;

import java.util.List;

public interface IScmAttributeValueService {

    String create(ScmAttributeValueCreateInputDto inputDto);

    int deleteById(IdRequest request);

    int update(ScmAttributeValueUpdateInputDto inputDto);

    int updateStatus(ScmAttributeValueUpdateStatusInputDto inputDto);

    int updateCode(ScmAttributeValueUpdateCodeInputDto inputDto);

    /**
     * 全量替换属性值关联的后台分类
     */
    int updateBackCategory(ScmAttributeValueUpdateBackCategoryInputDto inputDto);

    /**
     * 批量追加属性值关联的后台分类（已存在的关系保留原配置）
     */
    int batchAddBackCategory(ScmAttributeValueBatchAddBackCategoryInputDto inputDto);

    /**
     * 批量移除属性值关联的后台分类
     */
    int batchRemoveBackCategory(ScmAttributeValueBatchRemoveBackCategoryInputDto inputDto);

    ScmAttributeValueDetailOutputDto getById(IdRequest request);

    /**
     * 属性值列表查询：支持编码/名称/实际值模糊匹配，后台分类命中「该分类及其上下级分类」
     */
    List<ScmAttributeValueListOutputDto> listByCondition(ScmAttributeValueQueryInputDto inputDto);

    /**
     * 查询叶子节点某属性的属性值：
     * 1、叶子节点及其父级节点关联的属性值；
     * 2、未关联任何后台分类的属性值（视为全局可用）；
     * 3、同一属性值按「距离叶子越近优先级越高」去重，排序取命中的关联排序。
     */
    List<ScmAttributeValueSimpleListOutputDto> listByLeafBackCategory(
            ScmAttributeValueQueryLeafBackCategoryInputDto inputDto);

}