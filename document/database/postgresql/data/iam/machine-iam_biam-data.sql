INSERT INTO t_biam_user (id, username, status, password, code, phone, name, gender,
                        description, create_by, create_time, update_by, update_time)
VALUES ('root', 'root', 'ENABLE', '{noop}123456', 'ROOT', '110', '超级管理员', 'UNDEFINED', '', 'system', 1729736640000,
        'system', 1729736640000),
       ('admin', 'admin', 'ENABLE', '{noop}123456', 'ADMIN', '119', '管理员', 'UNDEFINED', '', 'system', 1729736640000,
        'system', 1729736640000),
       ('system', 'system', 'ENABLE', '{noop}123456', 'SYSTEM', '120', '系统', 'UNDEFINED', '', 'system', 1729736640000,
        'system', 1729736640000),
       ('demo', 'demo', 'ENABLE', '{noop}123456', 'DEMO', '114', 'demo', 'UNDEFINED', '', 'system', 1729736640000,
        'system', 1729736640000),
       ('guest', 'guest', 'ENABLE', '{noop}123456', 'GUEST', '111', '访客', 'UNDEFINED', '', 'system', 1729736640000,
        'system', 1729736640000);


INSERT INTO t_biam_user_type_relation (id, user_id, user_type, sort, create_by, create_time,
                                      update_by, update_time)
VALUES ('type001', 'root', 'COMPANY', 0, 'system', 1729736640000, 'system', 1729736640000),
       ('type002', 'admin', 'COMPANY', 0, 'system', 1729736640000, 'system', 1729736640000),
       ('type003', 'system', 'COMPANY', 0, 'system', 1729736640000, 'system', 1729736640000),
       ('type004', 'demo', 'COMPANY', 0, 'system', 1729736640000, 'system', 1729736640000),
       ('type005', 'guest', 'COMPANY', 0, 'system', 1729736640000, 'system', 1729736640000);


INSERT INTO t_biam_organization (id, parent_id, name, code, type, description, sort,
                                create_by, create_time, update_by, update_time)
VALUES ('operations', 'root', '运营', 'YWZZ202410240001', 'OPERATIONS', '运营根组织', 300, 'system', 1729736640000,
        'system', 1729736640000),
       ('marketing', 'root', '市场', 'YWZZ202410240011', 'MARKETING', '市场根组织', 100, 'system', 1729736640000,
        'system', 1729736640000),
       ('takeout', 'root', '外卖', 'YWZZ202410240111', 'TAKEOUT', '外卖根组织', 200, 'system', 1729736640000, 'system',
        1729736640000);


INSERT INTO t_biam_role
(id, parent_id, code, status, type, name, description, sort, create_by, create_time, update_by,
 update_time)
VALUES ('root', 'company', 'ROOT', 'ENABLE', 'COMPANY', '超级管理员', '超级管理员', 2834337826988, 'system',
        1729736640000, 'system', 1729736640000),
       ('admin', 'company', 'ADMIN', 'ENABLE', 'COMPANY', '管理员', '管理员', 2734337826988, 'system', 1729736640000,
        'system', 1729736640000);


INSERT INTO t_biam_user_organization_relation
(id, user_id, organization_id, organization_type, sort, create_by, create_time, update_by,
 update_time)
VALUES ('rootXXX1', 'root', 'operations', 'OPERATIONS', 800, 'system', 1729736640000, 'system', 1729736640000),
       ('rootXXX2', 'root', 'marketing', 'MARKETING', 800, 'system', 1729736640000, 'system', 1729736640000),
       ('rootXXX3', 'root', 'takeout', 'TAKEOUT', 800, 'system', 1729736640000, 'system', 1729736640000),
       ('adminXXX1', 'admin', 'operations', 'OPERATIONS', 800, 'system', 1729736640000, 'admin', 1729736640000),
       ('adminXXX2', 'admin', 'marketing', 'MARKETING', 800, 'system', 1729736640000, 'system', 1729736640000),
       ('adminXXX', 'admin', 'takeout', 'TAKEOUT', 800, 'system', 1729736640000, 'system', 1729736640000);


INSERT INTO t_biam_permission (id, parent_id, resource_type, code, name,
                              description, sort, create_by, create_time, update_by, update_time)
VALUES ('machine', 'root', 'APP', 'MACHINE', 'machine', 'machine', 800, 'system', 1729736640000, 'system',
        1729736640000),

       ('manage_app', 'machine', 'APP', 'MANAGE_APP', '管理端', '管理端', 800, 'system',
        1729736640000,
        'system', 1729736640000),
       ('partner_app', 'machine', 'APP', 'PARTNER_APP', '伙伴端', '伙伴端', 600, 'system', 1729736640000,
        'system', 1729736640000),
       ('customer_app', 'machine', 'APP', 'CUSTOMER_APP', '消费者端', '消费者端', 400, 'system', 1729736640000,
        'system', 1729736640000),
       ('openapi_app', 'machine', 'APP', 'OPENAPI_APP', '开放平台', '开放平台', 200, 'system', 1729736640000,
        'system', 1729736640000),

       ('system', 'manage_app', 'MODULE', 'MANAGE_APP:SYSTEM', '系统管理', '系统管理', 9000, 'system',
        1729736640000, 'system', 1729736640000),
       ('data', 'manage_app', 'MODULE', 'MANAGE_APP:DATA', '基础数据', '基础数据', 5000, 'system',
        1794726056000, 'system', 1794726056000),
       ('fm', 'manage_app', 'MODULE', 'MANAGE_APP:FM', '财务管理', '财务管理', 8000, 'system',
        1729736640000, 'system', 1729736640000),
       ('hrm', 'manage_app', 'MODULE', 'MANAGE_APP:HRM', '人力资源', '人力资源', 7000, 'system',
        1729736640000, 'system', 1729736640000),
       ('scm', 'manage_app', 'MODULE', 'MANAGE_APP:SCM', '供应链', '供应链', 6000, 'system',
        1729736640000, 'system', 1729736640000),
       ('crm', 'manage_app', 'MODULE', 'MANAGE_APP:CRM', '客户关系', '客户关系', 4000, 'system',
        1729736640000, 'system', 1729736640000),
       ('bi', 'manage_app', 'MODULE', 'MANAGE_APP:BI', '商业智能', '商业智能', 2000, 'root',
        1729736640000, 'system', 1729736640000),
       ('process_center', 'manage_app', 'MODULE', 'MANAGE_APP:PCE', '流程中心', '流程中心', 2000, 'root',
        1729736640000, 'system', 1729736640000),

       ('intelligent_center', 'manage_app', 'MODULE', 'MANAGE_APP:AI', '智能中心', '智能中心', 1500, 'root',
        1729736640000, 'system', 1729736640000),

       ('openapi_app_iam', 'openapi_app', 'MODULE', 'OPENAPI_APP:IAM', 'IAM', 'IAM', 1500, 'root',
        1729736640000, 'system', 1729736640000),
       ('openapi_app_data', 'openapi_app', 'MODULE', 'OPENAPI_APP:DATA', '基础数据', '基础数据', 1500, 'root',
        1729736640000, 'system', 1729736640000),
       ('openapi_app_crm', 'openapi_app', 'MODULE', 'OPENAPI_APP:CRM', '客户关系', '客户关系', 1500, 'root',
        1729736640000, 'system', 1729736640000)
;

-- 基础数据菜单骨架：模块 → 目录（DIRECTORY）→ 菜单（MENU）
-- 新增基础数据菜单时先并入已有目录，确无归属再开新目录，避免菜单平铺
INSERT INTO t_biam_permission (id, parent_id, resource_type, code, name, description, sort,
                               create_by, create_time, update_by, update_time)
VALUES ('data_common', 'data', 'DIRECTORY', 'MANAGE_APP:DATA:COMMON', '通用资料', '品牌、标签等跨业务域共用的主数据', 3000,
        'system', 1794726056000, 'system', 1794726056000),
       ('data_org', 'data', 'DIRECTORY', 'MANAGE_APP:DATA:ORG', '组织与渠道', '区域、门店等组织与渠道主数据', 2000,
        'system', 1794726056000, 'system', 1794726056000),
       ('data_content', 'data', 'DIRECTORY', 'MANAGE_APP:DATA:CONTENT', '内容管理', '素材等公共内容资产', 1000,
        'system', 1794726056000, 'system', 1794726056000),

       ('data_common_brand', 'data_common', 'MENU', 'MANAGE_APP:DATA:COMMON:BRAND', '品牌管理', '品牌管理', 2000,
        'system', 1794726056000, 'system', 1794726056000),
       ('data_common_tag', 'data_common', 'MENU', 'MANAGE_APP:DATA:COMMON:TAG', '标签管理', '标签管理', 1000,
        'system', 1794726056000, 'system', 1794726056000),

       ('data_org_area', 'data_org', 'MENU', 'MANAGE_APP:DATA:ORG:AREA', '区域管理', '区域管理', 2000,
        'system', 1794726056000, 'system', 1794726056000),
       ('data_org_shop', 'data_org', 'MENU', 'MANAGE_APP:DATA:ORG:SHOP', '门店管理', '门店管理', 1000,
        'system', 1794726056000, 'system', 1794726056000),

       ('data_content_material', 'data_content', 'MENU', 'MANAGE_APP:DATA:CONTENT:MATERIAL', '素材管理', '素材管理', 2000,
        'system', 1794726056000, 'system', 1794726056000)
;


INSERT INTO t_biam_role (id, parent_id, code, status, type, name, description, sort,
                        create_by, create_time, update_by, update_time)
VALUES ('chairman', 'company', 'CHAIRMAN', 'ENABLE', 'COMPANY', '董事长', '董事长', 2634337880000, 'system',
        1729736640000, 'system', 1729736640000),
       ('vice_president', 'company', 'VICE_PRESIDENT', 'ENABLE', 'COMPANY', '副总', '副总', 2634337870000, 'system',
        1729736640000, 'system', 1729736640000),
       ('general_manager', 'company', 'GENERAL_MANAGER', 'ENABLE', 'COMPANY', '总经理', '总经理', 2634337860000,
        'system', 1729736640000, 'system', 1729736640000),
       ('assistant_manager', 'company', 'ASSISTANT_MANAGER', 'ENABLE', 'COMPANY', '副经理', '副经理', 2634337850000,
        'system', 1729736640000, 'system', 1729736640000),
       ('director', 'company', 'DIRECTOR', 'ENABLE', 'COMPANY', '总监', '总监', 2634337840000, 'system', 1729736640000,
        'system', 1729736640000),
       ('deputy_director', 'company', 'DEPUTY_DIRECTOR', 'ENABLE', 'COMPANY', '副总监', '副总监', 2634337830000,
        'system', 1729736640000, 'system', 1729736640000),
       ('regional_director', 'company', 'REGIONAL_DIRECTOR', 'ENABLE', 'COMPANY', '大区总监', '大区总监', 2634337826000,
        'system', 1729736640000, 'system', 1729736640000),
       ('branch_manager', 'company', 'BRANCH_MANAGER', 'ENABLE', 'COMPANY', '分公司负责人', '分公司负责人',
        2634337820000, 'system', 1729736640000, 'system', 1729736640000),
       ('area_manager', 'company', 'AREA_MANAGER', 'ENABLE', 'COMPANY', '区域经理', '区域经理', 2634337800000, 'system',
        1729736640000, 'system', 1729736640000),
       ('manager', 'company', 'MANAGER', 'ENABLE', 'COMPANY', '经理', '经理', 2634337790000, 'system', 1729736640000,
        'system', 1729736640000),
       ('supervisor', 'company', 'SUPERVISOR', 'ENABLE', 'COMPANY', '主管', '主管', 2634337780000, 'system',
        1729736640000, 'system', 1729736640000),
       ('inspector', 'company', 'INSPECTOR', 'ENABLE', 'COMPANY', '督导', '督导', 2634337770000, 'system',
        1729736640000, 'system', 1729736640000),
       ('designer', 'company', 'DESIGNER', 'ENABLE', 'COMPANY', '设计师', '设计师', 2634337768000, 'system',
        1729736640000, 'system', 1729736640000),
       ('engineer', 'company', 'ENGINEER', 'ENABLE', 'COMPANY', '工程师', '工程师', 2634337766000, 'system',
        1729736640000, 'system', 1729736640000),
       ('specialist', 'company', 'SPECIALIST', 'ENABLE', 'COMPANY', '专员', '专员', 2634337740000, 'system',
        1729736640000, 'system', 1729736640000),
       ('guest', 'company', 'GUEST', 'ENABLE', 'COMPANY', '访客', '访客账户', 2634337740000, 'root',
        1729736640000, 'root', 1729736640000),

       ('franchisee', 'shop', 'FRANCHISEE', 'ENABLE', 'SHOP', '加盟商', '加盟商', 2634337730000, 'system',
        1729736640000, 'system', 1729736640000),
       ('store_manager', 'shop', 'STORE_MANAGER', 'ENABLE', 'SHOP', '店长', '店长', 2634337720000, 'system',
        1729736640000, 'system', 1729736640000),
       ('sales_clerk', 'shop', 'SALES_CLERK', 'ENABLE', 'SHOP', '店员', '店员', 2634337710000, 'system', 1729736640000,
        'system', 1729736640000),


       ('supplier', 'supplier', 'SUPPLIER', 'ENABLE', 'SUPPLIER', '供应商', '供应商', 2634337700000, 'system',
        1729736640000, 'system', 1729736640000),
       ('employee', 'supplier', 'EMPLOYEE', 'ENABLE', 'SUPPLIER', '员工', '员工', 2634337690000, 'system',
        1729736640000, 'system', 1729736640000),

       ('openapi_basic_read', 'openapi', 'OPENAPI_BASIC_READ', 'ENABLE', 'OPENAPI', '基础数据只读', '基础数据只读', 2634337690000, 'system',
        1729736640000, 'system', 1729736640000),
       ('openapi_basic_sync', 'openapi', 'OPENAPI_BASIC_SYNC', 'ENABLE', 'OPENAPI', '基础数据同步', '基础数据同步', 2634337690000, 'system',
        1729736640000, 'system', 1729736640000)
;


INSERT INTO t_biam_webhook_event_category (id, parent_id, code, name, sort, create_by, create_time, update_by, update_time)
VALUES ('webhook_event_category', 'root', 'WEC202610160001', '事件分类', 0, 'system', 1729736640000, 'system', 1729736640000)
ON CONFLICT (id) DO NOTHING;
