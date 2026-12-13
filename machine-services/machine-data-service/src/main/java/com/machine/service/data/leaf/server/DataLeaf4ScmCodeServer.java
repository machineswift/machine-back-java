package com.machine.service.data.leaf.server;

import com.machine.client.data.leaf.IDataLeaf4ScmCodeClient;
import com.machine.service.data.leaf.service.IDataLeafService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("server/data/leaf_4_scm")
public class DataLeaf4ScmCodeServer implements IDataLeaf4ScmCodeClient {

    private static final int DEFAULT_LENGTH = 4;
    private static final int DEFAULT_STEP = 8;

    @Autowired
    private IDataLeafService leafService;

    @Override
    @GetMapping("back_category_code")
    public String backCategoryCode() {
        return generateCode(CodePrefix.BACK_CATEGORY_CODE);
    }

    @Override
    @GetMapping("front_category_code")
    public String frontCategoryCode() {
        return generateCode(CodePrefix.FRONT_CATEGORY_CODE);
    }

    @Override
    @GetMapping("supplier_code")
    public String supplierCode() {
        return generateCode(CodePrefix.SUPPLIER_CODE);
    }

    @Override
    @GetMapping("franchisee_code")
    public String franchiseeCode() {
        return generateCode(CodePrefix.FRANCHISEE_CODE);
    }

    @Override
    @GetMapping("attribute_code")
    public String attributeCode() {
        return generateCode(CodePrefix.ATTRIBUTE_CODE);
    }

    @Override
    @GetMapping("attribute_group_code")
    public String attributeGroupCode() {
        return generateCode(CodePrefix.ATTRIBUTE_GROUP_CODE);
    }

    @Override
    @GetMapping("series_code")
    public String seriesCode() {
        return generateCode(CodePrefix.SERIES_CODE);
    }

    @Override
    @GetMapping("spu_code")
    public String spuCode() {
        return generateCode(CodePrefix.SPU_CODE);
    }

    @Override
    @GetMapping("product_code")
    public String productCode() {
        return generateCode(CodePrefix.PRODUCT_CODE);
    }

    private String generateCode(CodePrefix codePrefix) {
        return leafService.getKqBatchNo(
                codePrefix.code,
                codePrefix.prefix,
                DEFAULT_LENGTH,
                DEFAULT_STEP,
                codePrefix.description
        );
    }

    private enum CodePrefix {
        BACK_CATEGORY_CODE("BACK_CATEGORY_CODE_", "BC", "后台分类编码"),
        FRONT_CATEGORY_CODE("FRONT_CATEGORY_CODE_", "FC", "前台分类编码"),
        SUPPLIER_CODE("SCM_SUPPLIER_CODE_", "GYS", "供应商编码"),
        FRANCHISEE_CODE("SCM_FRANCHISEE_CODE_", "JMS", "加盟商编码"),
        ATTRIBUTE_CODE("SCM_ATTRIBUTE_CODE_", "AT", "属性编码"),
        ATTRIBUTE_GROUP_CODE("SCM_ATTRIBUTE_GROUP_CODE_", "PG", "属性分组编码"),
        SERIES_CODE("SCM_SERIES_CODE_", "SR", "商品系列编码"),
        SPU_CODE("SCM_SPU_CODE_", "SPU", "SPU编码"),
        PRODUCT_CODE("SCM_PRODUCT_CODE_", "PR", "商品编码");

        private final String code;
        private final String prefix;
        private final String description;

        CodePrefix(String code, String prefix,
                   String description) {
            this.code = code;
            this.prefix = prefix;
            this.description = description;
        }
    }
}
