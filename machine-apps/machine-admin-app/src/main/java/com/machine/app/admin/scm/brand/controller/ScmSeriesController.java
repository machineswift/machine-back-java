package com.machine.app.admin.scm.brand.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.admin.scm.brand.business.IScmSeriesBusiness;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesCreateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesQueryListRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesUpdateRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.request.ScmSeriesUpdateStatusRequestVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmSeriesDetailResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmSeriesListResponseVo;
import com.machine.app.admin.scm.brand.controller.vo.response.ScmSeriesSimpleListResponseVo;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.ActionTypeEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.IdResponse;
import com.machine.starter.web.accessLog.annotation.WebApiAccessLog;
import com.machine.starter.web.operateLog.annotation.WebOperationLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@Tag(name = "【SCM】商品系列管理")
@RestController
@RequestMapping("admin/scm/series")
public class ScmSeriesController {

    @Autowired
    private IScmSeriesBusiness seriesBusiness;

    @Operation(summary = "创建商品系列")
    @PostMapping("create")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:SERIES:CREATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SERIES,
            operateType = ActionTypeEnum.CREATE,
            operateName = "创建商品系列",
            moduleEntityId = "#request.name",
            content = "'创建商品系列：' + #request.name",
            diff = false,
            responseEnable = true)
    public IdResponse<String> create(@RequestBody @Validated ScmSeriesCreateRequestVo request) {
        log.info("创建商品系列，request={}", JSONUtil.toJsonStr(request));
        return new IdResponse<>(seriesBusiness.create(request));
    }

    @Operation(summary = "删除商品系列")
    @PostMapping("delete")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:SERIES:DELETE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SERIES,
            operateType = ActionTypeEnum.DELETE,
            operateName = "删除商品系列",
            moduleEntityId = "#request.id",
            content = "'删除商品系列：' + #request.id")
    public void deleteById(@RequestBody @Validated IdRequest request) {
        log.info("删除商品系列，id={}", request.getId());
        seriesBusiness.deleteById(request);
    }

    @Operation(summary = "修改商品系列")
    @PostMapping("update")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:SERIES:UPDATE')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SERIES,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改商品系列",
            moduleEntityId = "#request.id",
            content = "'修改商品系列：' + #request.name")
    public void update(@RequestBody @Validated ScmSeriesUpdateRequestVo request) {
        log.info("修改商品系列，request={}", JSONUtil.toJsonStr(request));
        seriesBusiness.update(request);
    }

    @Operation(summary = "修改商品系列状态")
    @PostMapping("update_status")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:SERIES:UPDATE_STATUS')")
    @WebOperationLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SERIES,
            operateType = ActionTypeEnum.UPDATE,
            operateName = "修改商品系列状态",
            moduleEntityId = "#request.id",
            content = "'修改商品系列状态：' + #request.id",
            diff = false)
    public void updateStatus(@RequestBody @Validated ScmSeriesUpdateStatusRequestVo request) {
        log.info("修改商品系列状态，request={}", JSONUtil.toJsonStr(request));
        seriesBusiness.updateStatus(request);
    }

    @Operation(summary = "查询商品系列详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:SERIES:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SERIES,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询商品系列详情")
    public ScmSeriesDetailResponseVo getById(@RequestBody @Valid IdRequest request) {
        return seriesBusiness.getById(request);
    }

    @Operation(summary = "查询商品系列简要列表（按品牌，下拉选择使用）")
    @PostMapping("list_simple")
    public List<ScmSeriesSimpleListResponseVo> listSimple(@RequestBody @Validated ScmSeriesQueryListRequestVo request) {
        return seriesBusiness.listSimple(request);
    }

    @Operation(summary = "查询商品系列列表（按品牌）")
    @PostMapping("list_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SCM:SERIES:LIST_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.SCM,
            moduleEntity = ModuleEntityEnum.SCM_SERIES,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询商品系列列表(按品牌)")
    public List<ScmSeriesListResponseVo> listExpand(@RequestBody @Validated ScmSeriesQueryListRequestVo request) {
        return seriesBusiness.listExpand(request);
    }

}
