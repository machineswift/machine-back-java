package com.machine.app.admin.scm.attribute.business.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.attribute.business.IScmAttributeValueBusiness;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueBatchAddBackCategoryRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueBatchRemoveBackCategoryRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueCreateRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueListByAttributeRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueQueryLeafBackCategoryRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueUpdateBackCategoryRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueUpdateRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueUpdateCodeRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueUpdateStatusRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.response.ScmAttributeValueBackCategoryItemResponseVo;
import com.machine.app.admin.scm.attribute.controller.vo.response.ScmAttributeValueDetailResponseVo;
import com.machine.app.admin.scm.attribute.controller.vo.response.ScmAttributeValueListResponseVo;
import com.machine.app.admin.scm.attribute.controller.vo.response.ScmAttributeValueSimpleListResponseVo;
import com.machine.client.iam.biam.user.IBIamUserClient;
import com.machine.client.iam.biam.user.dto.output.BIamUserDetailOutputDto;
import com.machine.client.scm.attribute.IScmAttributeValueClient;
import com.machine.client.scm.attribute.IScmBackCategoryAttributeValueRelationClient;
import com.machine.client.scm.attribute.dto.ScmAttributeValueBackCategoryItemDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueBatchAddBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueBatchRemoveBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueCreateInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueQueryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueQueryLeafBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateBackCategoryInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateCodeInputDto;
import com.machine.client.scm.attribute.dto.input.ScmAttributeValueUpdateStatusInputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueDetailOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueListOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmAttributeValueSimpleListOutputDto;
import com.machine.client.scm.attribute.dto.output.ScmBackCategoryAttributeValueRelationDetailOutputDto;
import com.machine.client.scm.category.dto.output.ScmBackCategoryTreeSimpleOutputDto;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.request.IdSetRequest;
import com.machine.sdk.base.tool.TreeUtil;
import com.machine.starter.redis.cache.scm.RedisScmBackCategoryCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ScmAttributeValueBusinessImpl implements IScmAttributeValueBusiness {

    @Autowired
    private IBIamUserClient userClient;

    @Autowired
    private IScmAttributeValueClient attributeValueClient;

    @Autowired
    private IScmBackCategoryAttributeValueRelationClient backCategoryAttributeValueRelationClient;

    @Autowired
    private RedisScmBackCategoryCache cacheScmBackCategory;

    @Override
    public String create(ScmAttributeValueCreateRequestVo request) {
        log.info("创建属性值，request={}", JSONUtil.toJsonStr(request));
        ScmAttributeValueCreateInputDto inputDto = JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmAttributeValueCreateInputDto.class);
        return attributeValueClient.create(inputDto);
    }

    @Override
    public void deleteById(IdRequest request) {
        log.info("删除属性值，id={}", request.getId());
        attributeValueClient.deleteById(request);
    }

    @Override
    public void update(ScmAttributeValueUpdateRequestVo request) {
        log.info("修改属性值，request={}", JSONUtil.toJsonStr(request));
        ScmAttributeValueUpdateInputDto inputDto = JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmAttributeValueUpdateInputDto.class);
        attributeValueClient.update(inputDto);
    }

    @Override
    public void updateStatus(ScmAttributeValueUpdateStatusRequestVo request) {
        log.info("修改属性值状态，request={}", JSONUtil.toJsonStr(request));
        ScmAttributeValueUpdateStatusInputDto inputDto = JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmAttributeValueUpdateStatusInputDto.class);
        attributeValueClient.updateStatus(inputDto);
    }

    @Override
    public void updateCode(ScmAttributeValueUpdateCodeRequestVo request) {
        log.info("修改属性值编码，request={}", JSONUtil.toJsonStr(request));
        ScmAttributeValueUpdateCodeInputDto inputDto = JSONUtil.toBean(JSONUtil.toJsonStr(request), ScmAttributeValueUpdateCodeInputDto.class);
        attributeValueClient.updateCode(inputDto);
    }

    @Override
    public void updateBackCategory(ScmAttributeValueUpdateBackCategoryRequestVo request) {
        log.info("修改属性值关联后台分类，request={}", JSONUtil.toJsonStr(request));
        ScmAttributeValueUpdateBackCategoryInputDto inputDto = new ScmAttributeValueUpdateBackCategoryInputDto();
        inputDto.setId(request.getId());
        inputDto.setBackCategoryItemList(
                JSONUtil.toList(JSONUtil.toJsonStr(request.getBackCategoryItemList()),
                        ScmAttributeValueBackCategoryItemDto.class));
        attributeValueClient.updateBackCategory(inputDto);
    }

    @Override
    public void batchAddBackCategory(ScmAttributeValueBatchAddBackCategoryRequestVo request) {
        ScmAttributeValueBatchAddBackCategoryInputDto inputDto = new ScmAttributeValueBatchAddBackCategoryInputDto();
        inputDto.setAttributeValueIdList(request.getAttributeValueIdList());
        inputDto.setBackCategoryItemList(
                JSONUtil.toList(JSONUtil.toJsonStr(request.getBackCategoryItemList()),
                        ScmAttributeValueBackCategoryItemDto.class));
        attributeValueClient.batchAddBackCategory(inputDto);
    }

    @Override
    public void batchRemoveBackCategory(ScmAttributeValueBatchRemoveBackCategoryRequestVo request) {
        ScmAttributeValueBatchRemoveBackCategoryInputDto inputDto = new ScmAttributeValueBatchRemoveBackCategoryInputDto();
        inputDto.setAttributeValueIdList(request.getAttributeValueIdList());
        inputDto.setBackCategoryIdList(request.getBackCategoryIdList());
        attributeValueClient.batchRemoveBackCategory(inputDto);
    }

    @Override
    public ScmAttributeValueDetailResponseVo getById(IdRequest request) {
        log.info("获取属性值详情，id={}", request.getId());
        ScmAttributeValueDetailOutputDto outputDto = attributeValueClient.getById(request);
        if (null == outputDto) {
            return null;
        }
        ScmAttributeValueDetailResponseVo responseVo = JSONUtil.toBean(
                JSONUtil.toJsonStr(outputDto), ScmAttributeValueDetailResponseVo.class);
        // 关联的后台分类列表
        responseVo.setBackCategoryList(listBackCategoryItem(request));
        // 填充用户信息
        fillUserName(responseVo);
        return responseVo;
    }

    @Override
    public List<ScmAttributeValueSimpleListResponseVo> listSimple(ScmAttributeValueListByAttributeRequestVo request) {
        log.info("根据属性ID查询属性值列表（组件弹窗），attributeId={}", request.getAttributeId());
        // 与属性库管理菜单共用同一个查询接口，差异（字段裁剪、关联数量/用户填充）在业务层处理
        List<ScmAttributeValueListOutputDto> outputDtoList = attributeValueClient.listByCondition(buildQueryInput(request));
        if (CollectionUtil.isEmpty(outputDtoList)) {
            return List.of();
        }
        return JSONUtil.toList(JSONUtil.toJsonStr(outputDtoList), ScmAttributeValueSimpleListResponseVo.class);
    }

    @Override
    public List<ScmAttributeValueSimpleListResponseVo> listByLeafBackCategory(
            ScmAttributeValueQueryLeafBackCategoryRequestVo request) {
        ScmAttributeValueQueryLeafBackCategoryInputDto inputDto = JSONUtil.toBean(
                JSONUtil.toJsonStr(request), ScmAttributeValueQueryLeafBackCategoryInputDto.class);
        List<ScmAttributeValueSimpleListOutputDto> outputDtoList =
                attributeValueClient.listByLeafBackCategory(inputDto);
        if (CollectionUtil.isEmpty(outputDtoList)) {
            return List.of();
        }
        return JSONUtil.toList(JSONUtil.toJsonStr(outputDtoList), ScmAttributeValueSimpleListResponseVo.class);
    }

    @Override
    public List<ScmAttributeValueListResponseVo> listExpand(ScmAttributeValueListByAttributeRequestVo request) {
        log.info("查询属性值列表，request={}", JSONUtil.toJsonStr(request));
        List<ScmAttributeValueListOutputDto> outputDtoList = attributeValueClient.listByCondition(buildQueryInput(request));
        if (CollectionUtil.isEmpty(outputDtoList)) {
            return List.of();
        }
        List<ScmAttributeValueListResponseVo> records = JSONUtil.toList(
                JSONUtil.toJsonStr(outputDtoList), ScmAttributeValueListResponseVo.class);
        fillBackCategoryCount(records);
        fillUserName(records);
        return records;
    }

    private ScmAttributeValueQueryInputDto buildQueryInput(ScmAttributeValueListByAttributeRequestVo request) {
        ScmAttributeValueQueryInputDto inputDto = new ScmAttributeValueQueryInputDto();
        inputDto.setAttributeId(request.getAttributeId());
        inputDto.setBackCategoryIdSet(request.getBackCategoryIdSet());
        inputDto.setCode(request.getCode());
        inputDto.setName(request.getName());
        inputDto.setValue(request.getValue());
        return inputDto;
    }

    private List<ScmAttributeValueBackCategoryItemResponseVo> listBackCategoryItem(IdRequest request) {
        List<ScmBackCategoryAttributeValueRelationDetailOutputDto> relationList =
                backCategoryAttributeValueRelationClient.listByAttributeValueId(request);
        if (CollectionUtil.isEmpty(relationList)) {
            return List.of();
        }
        List<ScmAttributeValueBackCategoryItemResponseVo> itemList = JSONUtil.toList(
                JSONUtil.toJsonStr(relationList), ScmAttributeValueBackCategoryItemResponseVo.class);
        fillBackCategoryInfo(itemList);
        return itemList;
    }

    private void fillBackCategoryCount(List<ScmAttributeValueListResponseVo> records) {
        Set<String> attributeValueIdSet = records.stream()
                .map(ScmAttributeValueListResponseVo::getId)
                .collect(Collectors.toSet());
        Map<String, Integer> countMap = backCategoryAttributeValueRelationClient
                .mapBackCategoryCountByAttributeValueIdSet(new IdSetRequest(attributeValueIdSet));
        if (null == countMap) {
            countMap = Map.of();
        }
        for (ScmAttributeValueListResponseVo record : records) {
            record.setBackCategoryNumber(countMap.getOrDefault(record.getId(), 0));
        }
    }

    private void fillBackCategoryInfo(List<ScmAttributeValueBackCategoryItemResponseVo> itemList) {
        Set<String> backCategoryIdSet = itemList.stream()
                .map(ScmAttributeValueBackCategoryItemResponseVo::getBackCategoryId)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(backCategoryIdSet)) {
            return;
        }
        ScmBackCategoryTreeSimpleOutputDto tree = cacheScmBackCategory.treeSimple();
        if (null == tree) {
            return;
        }
        Map<String, List<ScmBackCategoryTreeSimpleOutputDto>> nodeListMap =
                TreeUtil.getParentNodeListMap(tree, backCategoryIdSet);
        for (ScmAttributeValueBackCategoryItemResponseVo item : itemList) {
            List<ScmBackCategoryTreeSimpleOutputDto> nodeList = nodeListMap.get(item.getBackCategoryId());
            if (CollectionUtil.isNotEmpty(nodeList)) {
                // 去掉顶层虚拟分类
                nodeList = nodeList.subList(1, nodeList.size());
            }
            item.setBackCategoryFullName(joinBackCategoryName(nodeList));
            item.setBackCategoryCode(CollectionUtil.isEmpty(nodeList) ? null : nodeList.getLast().getCode());
        }
    }

    private String joinBackCategoryName(List<ScmBackCategoryTreeSimpleOutputDto> nodeList) {
        if (CollectionUtil.isEmpty(nodeList)) {
            return null;
        }
        return nodeList.stream()
                .map(ScmBackCategoryTreeSimpleOutputDto::getName)
                .collect(Collectors.joining("-"));
    }

    private void fillUserName(List<ScmAttributeValueListResponseVo> records) {
        Set<String> userIdSet = new HashSet<>();
        for (ScmAttributeValueListResponseVo record : records) {
            userIdSet.add(record.getCreateBy());
            userIdSet.add(record.getUpdateBy());
        }
        Map<String, BIamUserDetailOutputDto> userMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
        for (ScmAttributeValueListResponseVo record : records) {
            record.setCreateName(getUserName(userMap, record.getCreateBy()));
            record.setUpdateName(getUserName(userMap, record.getUpdateBy()));
        }
    }

    private void fillUserName(ScmAttributeValueDetailResponseVo responseVo) {
        Set<String> userIdSet = new HashSet<>();
        userIdSet.add(responseVo.getCreateBy());
        userIdSet.add(responseVo.getUpdateBy());
        Map<String, BIamUserDetailOutputDto> userMap = userClient.mapByIdSet(new IdSetRequest(userIdSet));
        responseVo.setCreateName(getUserName(userMap, responseVo.getCreateBy()));
        responseVo.setUpdateName(getUserName(userMap, responseVo.getUpdateBy()));
    }

    private String getUserName(Map<String, BIamUserDetailOutputDto> userMap, String userId) {
        BIamUserDetailOutputDto user = userMap.get(userId);
        return null == user ? null : user.getName();
    }
}
