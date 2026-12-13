package com.machine.app.iam.biam.log.controller;

import cn.hutool.json.JSONUtil;
import com.machine.app.iam.biam.log.business.IBIamAttachmentLogBusiness;
import com.machine.app.iam.biam.log.controller.vo.request.BIamAttachmentLogQueryPageRequestVo;
import com.machine.app.iam.biam.log.controller.vo.response.BIamAttachmentLogDetailResponseVo;
import com.machine.app.iam.biam.log.controller.vo.response.BIamAttachmentLogExpandListResponseVo;
import com.machine.sdk.base.envm.base.ModuleEntityEnum;
import com.machine.sdk.base.envm.base.ModuleEnum;
import com.machine.sdk.base.envm.base.audit.ActionTypeEnum;
import com.machine.sdk.base.envm.base.audit.OperateSourceEnum;
import com.machine.sdk.base.model.request.IdRequest;
import com.machine.sdk.base.model.response.PageResponse;
import com.machine.starter.web.accessLog.annotation.WebApiAccessLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "【IAM】附件日志模块")
@RestController
@RequestMapping("iam/biam/attachment_log")
public class BIamAttachmentLogController {

    @Autowired
    private IBIamAttachmentLogBusiness attachmentLogBusiness;

    @Operation(summary = "查询附件操作日志详情")
    @PostMapping("detail")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:LOG_CENTER:ATTACHMENT_LOG:DETAIL')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_ATTACHMENT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "查询附件操作日志详情")
    public BIamAttachmentLogDetailResponseVo detail(@RequestBody @Validated IdRequest request) {
        log.info("查询附件操作日志详情,request:{}", JSONUtil.toJsonStr(request));
        return attachmentLogBusiness.detail(request);
    }

    @Operation(summary = "分页查询附件操作日志")
    @PostMapping("page_expand")
    @PreAuthorize("hasAuthority('MANAGE_APP:SYSTEM:LOG_CENTER:ATTACHMENT_LOG:PAGE_EXPAND')")
    @WebApiAccessLog(operateSource = OperateSourceEnum.ADMIN_APP,
            module = ModuleEnum.DATA,
            moduleEntity = ModuleEntityEnum.DATA_ATTACHMENT,
            operateType = ActionTypeEnum.QUERY,
            operateName = "分页查询附件操作日志")
    public PageResponse<BIamAttachmentLogExpandListResponseVo> pageExpand(@RequestBody @Validated BIamAttachmentLogQueryPageRequestVo request) {
        log.info("分页查询附件操作日志,request:{}", JSONUtil.toJsonStr(request));
        return attachmentLogBusiness.pageExpand(request);
    }

}

