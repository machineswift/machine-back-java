package com.machine.app.admin.scm.attribute.business;

import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueBatchAddBackCategoryRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueBatchRemoveBackCategoryRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueCreateRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueListByAttributeRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueQueryLeafBackCategoryRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueUpdateBackCategoryRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueUpdateRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueUpdateCodeRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.request.ScmAttributeValueUpdateStatusRequestVo;
import com.machine.app.admin.scm.attribute.controller.vo.response.ScmAttributeValueListResponseVo;
import com.machine.app.admin.scm.attribute.controller.vo.response.ScmAttributeValueDetailResponseVo;
import com.machine.app.admin.scm.attribute.controller.vo.response.ScmAttributeValueSimpleListResponseVo;
import com.machine.sdk.base.model.request.IdRequest;

import java.util.List;

public interface IScmAttributeValueBusiness {

    String create(ScmAttributeValueCreateRequestVo request);

    void deleteById(IdRequest request);

    void update(ScmAttributeValueUpdateRequestVo request);

    void updateStatus(ScmAttributeValueUpdateStatusRequestVo request);

    void updateCode(ScmAttributeValueUpdateCodeRequestVo request);

    /**
     * 全量替换属性值关联的后台分类
     */
    void updateBackCategory(ScmAttributeValueUpdateBackCategoryRequestVo request);

    /**
     * 批量追加属性值关联的后台分类
     */
    void batchAddBackCategory(ScmAttributeValueBatchAddBackCategoryRequestVo request);

    /**
     * 批量移除属性值关联的后台分类
     */
    void batchRemoveBackCategory(ScmAttributeValueBatchRemoveBackCategoryRequestVo request);

    /**
     * 查询属性值详情（含关联的后台分类）
     */
    ScmAttributeValueDetailResponseVo getById(IdRequest request);

    List<ScmAttributeValueSimpleListResponseVo> listSimple(ScmAttributeValueListByAttributeRequestVo request);

    /**
     * 查询叶子节点某属性的属性值（含父节点及未关联分类的属性值）
     */
    List<ScmAttributeValueSimpleListResponseVo> listByLeafBackCategory(
            ScmAttributeValueQueryLeafBackCategoryRequestVo request);

    List<ScmAttributeValueListResponseVo> listExpand(ScmAttributeValueListByAttributeRequestVo request);
}
