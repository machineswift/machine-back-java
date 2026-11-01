INSERT INTO t_data_system_config (id, category, code, content, create_by, create_time, update_by, update_time)
VALUES ('bei_sen_root_department_id', 'BEI_SEN', 'ROOT_DEPARTMENT_ID', '900609093', 'system', 1729736640000, 'system',
        1729736640000);

INSERT INTO t_data_label_category (id, parent_id, code, sort, name, create_by, create_time, update_by, update_time)
VALUES ('shop_label_category', 'root', 'SHOP_LABEL_CATEGORY', 1, '门店', 'system', 1729736640000, 'system',
        1729736640000);

INSERT INTO t_data_label (id, category_id, code, sort, name, create_by, create_time, update_by, update_time)
VALUES ('shop_label', 'shop_label_category', 'SHOP_LABEL', 0, '门店', 'system', 1729736640000, 'system', 1729736640000);


DELETE
FROM t_data_company_employee;
INSERT INTO t_data_company_employee (id, user_id, employee_status, create_by, create_time, update_by, update_time)
VALUES ('employee_root', 'root', 'FULL_TIME', 'system', 1729736640000, 'system', 1729736640000),
       ('employee_admin', 'admin', 'FULL_TIME', 'system', 1729736640000, 'system', 1729736640000),
       ('employee_system', 'system', 'FULL_TIME', 'system', 1729736640000, 'system', 1729736640000);


DELETE
FROM t_data_material_category;
INSERT INTO t_data_material_category (id, parent_id, code, name, sort, create_by, create_time, update_by, update_time)
VALUES ('material_category', 'root', 'MC202505010001', '素材根分类', 0, 'system', 1729736640000, 'system', 1729736640000);

INSERT INTO t_data_brand_category (id, parent_id, code, name, sort, create_by, create_time, update_by, update_time)
VALUES ('brand_category', 'root', 'BC202610100001', '品牌根分类', 0, 'system', 1729736640000, 'system', 1729736640000)
ON CONFLICT (id) DO NOTHING;


DELETE FROM t_data_tag_category;
INSERT INTO t_data_tag_category (id, parent_id, name, code, type, sort, description,
                                 create_by, create_time, update_by, update_time)
VALUES ('customer', 'root', '客户', 'TC202410240001', 'CUSTOMER', 300, '客户根组织',
        'system', 1729736640000, 'system', 1729736640000),
       ('shop', 'root', '门店', 'TC202410240011', 'SHOP', 100, '门店根组织',
        'system', 1729736640000, 'system', 1729736640000),
       ('item', 'root', '商品', 'TC202410240111', 'ITEM', 200, '商品根组织',
        'system', 1729736640000, 'system', 1729736640000);
