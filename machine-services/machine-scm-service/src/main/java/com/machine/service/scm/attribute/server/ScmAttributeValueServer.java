package com.machine.service.scm.attribute.server;

import cn.hutool.json.JSONUtil;
import com.machine.client.scm.attribute.IScmAttributeValueClient;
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
import com.machine.service.scm.attribute.service.IScmAttributeValueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("server/scm/attribute/attribute_value")
public class ScmAttributeValueServer implements IScmAttributeValueClient {

    @Autowired
    private IScmAttributeValueService attributeValueService;

    @Override
    @PostMapping("create")
    public String create(@RequestBody @Validated ScmAttributeValueCreateInputDto inputDto) {
        log.info("创建属性值，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return attributeValueService.create(inputDto);
    }

    @Override
    @PostMapping("delete")
    public int deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除属性值，id={}", request.getId());
        return attributeValueService.deleteById(request);
    }

    @Override
    @PostMapping("update")
    public int update(@RequestBody @Validated ScmAttributeValueUpdateInputDto inputDto) {
        log.info("修改属性值，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return attributeValueService.update(inputDto);
    }

    @Override
    @PostMapping("update_status")
    public int updateStatus(@RequestBody @Validated ScmAttributeValueUpdateStatusInputDto inputDto) {
        log.info("修改属性值状态，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return attributeValueService.updateStatus(inputDto);
    }

    @Override
    @PostMapping("update_code")
    public int updateCode(@RequestBody @Validated ScmAttributeValueUpdateCodeInputDto inputDto) {
        log.info("修改属性值编码，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return attributeValueService.updateCode(inputDto);
    }

    @Override
    @PostMapping("update_back_category")
    public int updateBackCategory(@RequestBody @Validated ScmAttributeValueUpdateBackCategoryInputDto inputDto) {
        log.info("修改属性值关联后台分类，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return attributeValueService.updateBackCategory(inputDto);
    }

    @Override
    @PostMapping("batch_add_back_category")
    public int batchAddBackCategory(@RequestBody @Validated ScmAttributeValueBatchAddBackCategoryInputDto inputDto) {
        log.info("批量追加属性值关联后台分类，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return attributeValueService.batchAddBackCategory(inputDto);
    }

    @Override
    @PostMapping("batch_remove_back_category")
    public int batchRemoveBackCategory(@RequestBody @Validated ScmAttributeValueBatchRemoveBackCategoryInputDto inputDto) {
        log.info("批量移除属性值关联后台分类，inputDto={}", JSONUtil.toJsonStr(inputDto));
        return attributeValueService.batchRemoveBackCategory(inputDto);
    }

    @Override
    @PostMapping("detail")
    public ScmAttributeValueDetailOutputDto getById(@RequestBody @Validated IdRequest request) {
        return attributeValueService.getById(request);
    }

    @Override
    @PostMapping("list_by_condition")
    public List<ScmAttributeValueListOutputDto> listByCondition(
            @RequestBody @Validated ScmAttributeValueQueryInputDto inputDto) {
        return attributeValueService.listByCondition(inputDto);
    }

    @Override
    @PostMapping("list_by_leaf_back_category")
    public List<ScmAttributeValueSimpleListOutputDto> listByLeafBackCategory(
            @RequestBody @Validated ScmAttributeValueQueryLeafBackCategoryInputDto inputDto) {
        return attributeValueService.listByLeafBackCategory(inputDto);
    }
}