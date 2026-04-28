-- 食堂管理系统数据库初始化脚本
-- 数据库版本: 1.0
-- 创建日期: 2026-04-28

-- 创建数据库
CREATE DATABASE IF NOT EXISTS canteen_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE canteen_db;

-- =============================================
-- 基础设置模块表结构
-- =============================================

-- 1. 用户表 (sys_user)
CREATE TABLE IF NOT EXISTS sys_user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密存储)',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0-未知, 1-男, 2-女',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    user_type TINYINT NOT NULL COMMENT '用户类型: 1-管理员, 2-食堂工作人员, 3-就餐人员',
    dept_id BIGINT COMMENT '部门/班级ID',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    last_login_time DATETIME COMMENT '最后登录时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_username (username),
    INDEX idx_user_type (user_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 角色表 (sys_role)
CREATE TABLE IF NOT EXISTS sys_role (
    role_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 3. 权限表 (sys_permission)
CREATE TABLE IF NOT EXISTS sys_permission (
    perm_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID',
    perm_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    perm_code VARCHAR(100) NOT NULL COMMENT '权限编码',
    perm_type TINYINT NOT NULL COMMENT '权限类型: 1-菜单, 2-按钮, 3-接口',
    path VARCHAR(255) COMMENT '路由路径(菜单类型)',
    component VARCHAR(255) COMMENT '组件路径(菜单类型)',
    icon VARCHAR(50) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id),
    INDEX idx_perm_type (perm_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 4. 用户角色关联表 (sys_user_role)
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id),
    FOREIGN KEY (user_id) REFERENCES sys_user(user_id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES sys_role(role_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 5. 角色权限关联表 (sys_role_permission)
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    perm_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_perm (role_id, perm_id),
    INDEX idx_role_id (role_id),
    INDEX idx_perm_id (perm_id),
    FOREIGN KEY (role_id) REFERENCES sys_role(role_id) ON DELETE CASCADE,
    FOREIGN KEY (perm_id) REFERENCES sys_permission(perm_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 6. 部门/班级表 (sys_dept)
CREATE TABLE IF NOT EXISTS sys_dept (
    dept_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    dept_name VARCHAR(100) NOT NULL COMMENT '部门名称',
    dept_code VARCHAR(50) NOT NULL COMMENT '部门编码',
    dept_type TINYINT NOT NULL COMMENT '部门类型: 1-企业部门, 2-学校班级, 3-社区组织',
    manager VARCHAR(50) COMMENT '负责人',
    phone VARCHAR(20) COMMENT '联系电话',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id),
    INDEX idx_dept_type (dept_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门/班级表';

-- 7. 食堂信息表 (canteen_info)
CREATE TABLE IF NOT EXISTS canteen_info (
    canteen_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '食堂ID',
    canteen_name VARCHAR(100) NOT NULL COMMENT '食堂名称',
    canteen_type TINYINT NOT NULL COMMENT '食堂类型: 1-企业食堂, 2-学校食堂, 3-社区食堂',
    address VARCHAR(255) COMMENT '地址',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    business_hours VARCHAR(255) COMMENT '营业时间',
    max_capacity INT DEFAULT 0 COMMENT '最大容纳人数',
    description TEXT COMMENT '食堂描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-关闭, 1-营业中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_canteen_type (canteen_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食堂信息表';

-- 8. 系统配置表 (sys_config)
CREATE TABLE IF NOT EXISTS sys_config (
    config_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_name VARCHAR(100) NOT NULL COMMENT '配置名称',
    config_type TINYINT DEFAULT 1 COMMENT '配置类型: 1-系统配置, 2-业务配置',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- =============================================
-- 采购管理模块表结构
-- =============================================

-- 9. 供应商表 (supplier)
CREATE TABLE IF NOT EXISTS supplier (
    supplier_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '供应商ID',
    supplier_name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    supplier_code VARCHAR(50) NOT NULL UNIQUE COMMENT '供应商编码',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(255) COMMENT '地址',
    email VARCHAR(100) COMMENT '邮箱',
    bank_name VARCHAR(100) COMMENT '开户银行',
    bank_account VARCHAR(50) COMMENT '银行账号',
    business_license VARCHAR(255) COMMENT '营业执照图片URL',
    health_license VARCHAR(255) COMMENT '卫生许可证图片URL',
    credit_level TINYINT DEFAULT 3 COMMENT '信用等级: 1-优秀, 2-良好, 3-一般, 4-较差',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_supplier_name (supplier_name),
    INDEX idx_credit_level (credit_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 10. 物料分类表 (material_category)
CREATE TABLE IF NOT EXISTS material_category (
    category_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(50) NOT NULL COMMENT '分类编码',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料分类表';

-- 11. 物料表 (material)
CREATE TABLE IF NOT EXISTS material (
    material_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '物料ID',
    material_name VARCHAR(100) NOT NULL COMMENT '物料名称',
    material_code VARCHAR(50) NOT NULL UNIQUE COMMENT '物料编码',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    unit VARCHAR(20) NOT NULL COMMENT '单位',
    spec VARCHAR(100) COMMENT '规格型号',
    supplier_id BIGINT COMMENT '默认供应商ID',
    min_stock DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低库存',
    max_stock DECIMAL(10,2) DEFAULT 99999.99 COMMENT '最高库存',
    warning_threshold DECIMAL(10,2) DEFAULT 0.00 COMMENT '预警阈值',
    shelf_life INT DEFAULT 0 COMMENT '保质期(天)',
    description TEXT COMMENT '物料描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_category_id (category_id),
    INDEX idx_material_name (material_name),
    FOREIGN KEY (category_id) REFERENCES material_category(category_id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料表';

-- 12. 采购订单表 (purchase_order)
CREATE TABLE IF NOT EXISTS purchase_order (
    order_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    order_date DATE NOT NULL COMMENT '订单日期',
    expected_delivery_date DATE COMMENT '预计交货日期',
    actual_delivery_date DATE COMMENT '实际交货日期',
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '订单总金额',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待确认, 1-已确认, 2-部分入库, 3-全部入库, 4-已取消',
    order_user_id BIGINT NOT NULL COMMENT '下单人ID',
    confirm_user_id BIGINT COMMENT '确认人ID',
    confirm_time DATETIME COMMENT '确认时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_order_no (order_no),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_order_date (order_date),
    INDEX idx_status (status),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (order_user_id) REFERENCES sys_user(user_id),
    FOREIGN KEY (confirm_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单表';

-- 13. 采购订单明细表 (purchase_order_detail)
CREATE TABLE IF NOT EXISTS purchase_order_detail (
    detail_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    quantity DECIMAL(10,2) NOT NULL COMMENT '采购数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    amount DECIMAL(12,2) NOT NULL COMMENT '金额',
    received_quantity DECIMAL(10,2) DEFAULT 0.00 COMMENT '已入库数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_order_id (order_id),
    INDEX idx_material_id (material_id),
    FOREIGN KEY (order_id) REFERENCES purchase_order(order_id) ON DELETE CASCADE,
    FOREIGN KEY (material_id) REFERENCES material(material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单明细表';

-- 14. 采购入库表 (purchase_inbound)
CREATE TABLE IF NOT EXISTS purchase_inbound (
    inbound_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '入库ID',
    inbound_no VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
    order_id BIGINT COMMENT '关联订单ID(可选)',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    inbound_date DATE NOT NULL COMMENT '入库日期',
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '入库总金额',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待审核, 1-已审核, 2-已取消',
    inbound_user_id BIGINT NOT NULL COMMENT '入库人ID',
    audit_user_id BIGINT COMMENT '审核人ID',
    audit_time DATETIME COMMENT '审核时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_inbound_no (inbound_no),
    INDEX idx_order_id (order_id),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_inbound_date (inbound_date),
    INDEX idx_status (status),
    FOREIGN KEY (order_id) REFERENCES purchase_order(order_id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (inbound_user_id) REFERENCES sys_user(user_id),
    FOREIGN KEY (audit_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购入库表';

-- 15. 采购入库明细表 (purchase_inbound_detail)
CREATE TABLE IF NOT EXISTS purchase_inbound_detail (
    detail_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    inbound_id BIGINT NOT NULL COMMENT '入库ID',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    quantity DECIMAL(10,2) NOT NULL COMMENT '入库数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    amount DECIMAL(12,2) NOT NULL COMMENT '金额',
    batch_no VARCHAR(50) COMMENT '批次号',
    production_date DATE COMMENT '生产日期',
    expiry_date DATE COMMENT '过期日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_inbound_id (inbound_id),
    INDEX idx_material_id (material_id),
    FOREIGN KEY (inbound_id) REFERENCES purchase_inbound(inbound_id) ON DELETE CASCADE,
    FOREIGN KEY (material_id) REFERENCES material(material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购入库明细表';

-- =============================================
-- 库存管理模块表结构
-- =============================================

-- 16. 仓库表 (warehouse)
CREATE TABLE IF NOT EXISTS warehouse (
    warehouse_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '仓库ID',
    warehouse_name VARCHAR(100) NOT NULL COMMENT '仓库名称',
    warehouse_code VARCHAR(50) NOT NULL UNIQUE COMMENT '仓库编码',
    canteen_id BIGINT NOT NULL COMMENT '所属食堂ID',
    manager_id BIGINT COMMENT '管理员ID',
    warehouse_type TINYINT DEFAULT 1 COMMENT '仓库类型: 1-原料库, 2-成品库, 3-冷冻库, 4-冷藏库',
    location VARCHAR(255) COMMENT '位置',
    capacity DECIMAL(10,2) DEFAULT 0.00 COMMENT '容量',
    used_capacity DECIMAL(10,2) DEFAULT 0.00 COMMENT '已用容量',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_warehouse_type (warehouse_type),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (manager_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库表';

-- 17. 库存表 (inventory)
CREATE TABLE IF NOT EXISTS inventory (
    inventory_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    quantity DECIMAL(10,2) DEFAULT 0.00 COMMENT '库存数量',
    locked_quantity DECIMAL(10,2) DEFAULT 0.00 COMMENT '锁定数量',
    available_quantity DECIMAL(10,2) DEFAULT 0.00 COMMENT '可用数量',
    unit VARCHAR(20) NOT NULL COMMENT '单位',
    average_price DECIMAL(10,4) DEFAULT 0.0000 COMMENT '平均单价',
    total_value DECIMAL(12,2) DEFAULT 0.00 COMMENT '库存总值',
    last_inbound_time DATETIME COMMENT '最后入库时间',
    last_outbound_time DATETIME COMMENT '最后出库时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_material_warehouse (material_id, warehouse_id),
    INDEX idx_material_id (material_id),
    INDEX idx_warehouse_id (warehouse_id),
    FOREIGN KEY (material_id) REFERENCES material(material_id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouse(warehouse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 18. 库存批次表 (inventory_batch)
CREATE TABLE IF NOT EXISTS inventory_batch (
    batch_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '批次ID',
    batch_no VARCHAR(50) NOT NULL UNIQUE COMMENT '批次号',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    quantity DECIMAL(10,2) NOT NULL COMMENT '批次数量',
    available_quantity DECIMAL(10,2) NOT NULL COMMENT '可用数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    production_date DATE COMMENT '生产日期',
    expiry_date DATE COMMENT '过期日期',
    inbound_id BIGINT COMMENT '入库单ID',
    supplier_id BIGINT COMMENT '供应商ID',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-已用完, 1-正常, 2-已过期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_material_id (material_id),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_batch_no (batch_no),
    INDEX idx_expiry_date (expiry_date),
    FOREIGN KEY (material_id) REFERENCES material(material_id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouse(warehouse_id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存批次表';

-- 19. 库存变动记录表 (inventory_record)
CREATE TABLE IF NOT EXISTS inventory_record (
    record_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    record_type TINYINT NOT NULL COMMENT '变动类型: 1-入库, 2-出库, 3-盘点, 4-调拨, 5-报损, 6-报溢',
    business_type VARCHAR(50) COMMENT '业务类型',
    business_no VARCHAR(50) COMMENT '业务单号',
    before_quantity DECIMAL(10,2) NOT NULL COMMENT '变动前数量',
    change_quantity DECIMAL(10,2) NOT NULL COMMENT '变动数量(正为增加,负为减少)',
    after_quantity DECIMAL(10,2) NOT NULL COMMENT '变动后数量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    total_amount DECIMAL(12,2) COMMENT '金额',
    batch_no VARCHAR(50) COMMENT '批次号',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    operate_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_material_id (material_id),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_record_type (record_type),
    INDEX idx_business_no (business_no),
    INDEX idx_operate_time (operate_time),
    FOREIGN KEY (material_id) REFERENCES material(material_id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouse(warehouse_id),
    FOREIGN KEY (operator_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动记录表';

-- 20. 库存预警记录表 (inventory_alert)
CREATE TABLE IF NOT EXISTS inventory_alert (
    alert_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预警ID',
    alert_type TINYINT NOT NULL COMMENT '预警类型: 1-库存不足, 2-库存超储, 3-即将过期, 4-已过期',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    batch_no VARCHAR(50) COMMENT '批次号(过期预警时使用)',
    current_quantity DECIMAL(10,2) COMMENT '当前数量',
    threshold_quantity DECIMAL(10,2) COMMENT '阈值数量',
    expiry_date DATE COMMENT '过期日期',
    days_until_expiry INT COMMENT '距过期天数',
    alert_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '预警时间',
    is_handled TINYINT DEFAULT 0 COMMENT '是否已处理: 0-未处理, 1-已处理',
    handle_time DATETIME COMMENT '处理时间',
    handle_user_id BIGINT COMMENT '处理人ID',
    handle_remark VARCHAR(500) COMMENT '处理备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_alert_type (alert_type),
    INDEX idx_material_id (material_id),
    INDEX idx_is_handled (is_handled),
    INDEX idx_alert_time (alert_time),
    FOREIGN KEY (material_id) REFERENCES material(material_id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouse(warehouse_id),
    FOREIGN KEY (handle_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警记录表';

-- 21. 库存盘点表 (inventory_check)
CREATE TABLE IF NOT EXISTS inventory_check (
    check_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '盘点ID',
    check_no VARCHAR(50) NOT NULL UNIQUE COMMENT '盘点单号',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    warehouse_id BIGINT COMMENT '仓库ID(为空则盘点所有仓库)',
    check_date DATE NOT NULL COMMENT '盘点日期',
    check_type TINYINT NOT NULL COMMENT '盘点类型: 1-月度盘点, 2-季度盘点, 3-年度盘点, 4-临时盘点',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待盘点, 1-盘点中, 2-已完成, 3-已取消',
    check_user_id BIGINT NOT NULL COMMENT '盘点人ID',
    audit_user_id BIGINT COMMENT '审核人ID',
    audit_time DATETIME COMMENT '审核时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_check_no (check_no),
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_check_date (check_date),
    INDEX idx_status (status),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouse(warehouse_id),
    FOREIGN KEY (check_user_id) REFERENCES sys_user(user_id),
    FOREIGN KEY (audit_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点表';

-- 22. 库存盘点明细表 (inventory_check_detail)
CREATE TABLE IF NOT EXISTS inventory_check_detail (
    detail_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    check_id BIGINT NOT NULL COMMENT '盘点ID',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    book_quantity DECIMAL(10,2) NOT NULL COMMENT '账面数量',
    actual_quantity DECIMAL(10,2) NOT NULL COMMENT '实际数量',
    diff_quantity DECIMAL(10,2) NOT NULL COMMENT '差异数量',
    unit_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    diff_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '差异金额',
    diff_type TINYINT COMMENT '差异类型: 1-盘盈, 2-盘亏, 0-无差异',
    is_handled TINYINT DEFAULT 0 COMMENT '是否已处理: 0-未处理, 1-已处理',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_check_id (check_id),
    INDEX idx_material_id (material_id),
    INDEX idx_is_handled (is_handled),
    FOREIGN KEY (check_id) REFERENCES inventory_check(check_id) ON DELETE CASCADE,
    FOREIGN KEY (material_id) REFERENCES material(material_id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouse(warehouse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点明细表';

-- =============================================
-- 菜品管理模块表结构
-- =============================================

-- 23. 菜品分类表 (dish_category)
CREATE TABLE IF NOT EXISTS dish_category (
    category_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(50) NOT NULL COMMENT '分类编码',
    canteen_id BIGINT NOT NULL COMMENT '所属食堂ID',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_parent_id (parent_id),
    INDEX idx_canteen_id (canteen_id),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- 24. 菜品表 (dish)
CREATE TABLE IF NOT EXISTS dish (
    dish_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜品ID',
    dish_name VARCHAR(100) NOT NULL COMMENT '菜品名称',
    dish_code VARCHAR(50) NOT NULL COMMENT '菜品编码',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    canteen_id BIGINT NOT NULL COMMENT '所属食堂ID',
    price DECIMAL(10,2) NOT NULL COMMENT '售价',
    cost_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本价',
    member_price DECIMAL(10,2) COMMENT '会员价',
    unit VARCHAR(20) DEFAULT '份' COMMENT '单位',
    image VARCHAR(255) COMMENT '菜品图片URL',
    description TEXT COMMENT '菜品描述',
    taste VARCHAR(100) COMMENT '口味',
    nutrition VARCHAR(255) COMMENT '营养信息',
    allergens VARCHAR(255) COMMENT '过敏原信息',
    prep_time INT DEFAULT 0 COMMENT '制作时间(分钟)',
    calories INT DEFAULT 0 COMMENT '卡路里',
    is_spicy TINYINT DEFAULT 0 COMMENT '是否辣: 0-否, 1-微辣, 2-中辣, 3-特辣',
    is_vegetarian TINYINT DEFAULT 0 COMMENT '是否素食: 0-否, 1-是',
    is_recommend TINYINT DEFAULT 0 COMMENT '是否推荐: 0-否, 1-是',
    is_new TINYINT DEFAULT 0 COMMENT '是否新品: 0-否, 1-是',
    daily_limit INT DEFAULT -1 COMMENT '每日限量(-1表示不限)',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-下架, 1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_category_id (category_id),
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_dish_name (dish_name),
    INDEX idx_status (status),
    FOREIGN KEY (category_id) REFERENCES dish_category(category_id),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- 25. 菜品物料关联表 (dish_material)
CREATE TABLE IF NOT EXISTS dish_material (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    dish_id BIGINT NOT NULL COMMENT '菜品ID',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    quantity DECIMAL(10,2) NOT NULL COMMENT '用量',
    unit VARCHAR(20) NOT NULL COMMENT '单位',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_dish_material (dish_id, material_id),
    INDEX idx_dish_id (dish_id),
    INDEX idx_material_id (material_id),
    FOREIGN KEY (dish_id) REFERENCES dish(dish_id) ON DELETE CASCADE,
    FOREIGN KEY (material_id) REFERENCES material(material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品物料关联表';

-- 26. 菜谱表 (recipe)
CREATE TABLE IF NOT EXISTS recipe (
    recipe_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜谱ID',
    recipe_name VARCHAR(100) NOT NULL COMMENT '菜谱名称',
    canteen_id BIGINT NOT NULL COMMENT '所属食堂ID',
    start_date DATE NOT NULL COMMENT '开始日期',
    end_date DATE NOT NULL COMMENT '结束日期',
    recipe_type TINYINT NOT NULL COMMENT '菜谱类型: 1-周菜谱, 2-月菜谱, 3-临时菜谱',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-草稿, 1-已发布, 2-已取消',
    create_user_id BIGINT NOT NULL COMMENT '创建人ID',
    publish_user_id BIGINT COMMENT '发布人ID',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_start_date (start_date),
    INDEX idx_status (status),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (create_user_id) REFERENCES sys_user(user_id),
    FOREIGN KEY (publish_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱表';

-- 27. 菜谱明细表 (recipe_detail)
CREATE TABLE IF NOT EXISTS recipe_detail (
    detail_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    recipe_id BIGINT NOT NULL COMMENT '菜谱ID',
    recipe_date DATE NOT NULL COMMENT '菜谱日期',
    meal_type TINYINT NOT NULL COMMENT '餐次: 1-早餐, 2-午餐, 3-晚餐, 4-夜宵',
    dish_id BIGINT NOT NULL COMMENT '菜品ID',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_recipe_id (recipe_id),
    INDEX idx_recipe_date (recipe_date),
    INDEX idx_meal_type (meal_type),
    FOREIGN KEY (recipe_id) REFERENCES recipe(recipe_id) ON DELETE CASCADE,
    FOREIGN KEY (dish_id) REFERENCES dish(dish_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱明细表';

-- =============================================
-- 就餐与结算模块表结构
-- =============================================

-- 28. 饭卡表 (meal_card)
CREATE TABLE IF NOT EXISTS meal_card (
    card_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '饭卡ID',
    card_no VARCHAR(50) NOT NULL UNIQUE COMMENT '卡号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    card_type TINYINT DEFAULT 1 COMMENT '卡类型: 1-普通卡, 2-员工卡, 3-学生卡, 4-临时卡',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
    frozen_balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '冻结余额',
    total_recharge DECIMAL(12,2) DEFAULT 0.00 COMMENT '累计充值',
    total_consume DECIMAL(12,2) DEFAULT 0.00 COMMENT '累计消费',
    issue_date DATE NOT NULL COMMENT '发卡日期',
    expiry_date DATE COMMENT '过期日期',
    password VARCHAR(255) COMMENT '消费密码(加密)',
    is_password_protected TINYINT DEFAULT 0 COMMENT '是否密码保护: 0-否, 1-是',
    daily_limit DECIMAL(10,2) DEFAULT -1.00 COMMENT '每日消费限额(-1表示不限)',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-挂失, 1-正常, 2-冻结, 3-注销',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_card_no (card_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饭卡表';

-- 29. 饭卡充值记录表 (meal_card_recharge)
CREATE TABLE IF NOT EXISTS meal_card_recharge (
    recharge_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '充值ID',
    recharge_no VARCHAR(50) NOT NULL UNIQUE COMMENT '充值单号',
    card_id BIGINT NOT NULL COMMENT '饭卡ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    recharge_amount DECIMAL(10,2) NOT NULL COMMENT '充值金额',
    gift_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '赠送金额',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '到账金额',
    before_balance DECIMAL(10,2) NOT NULL COMMENT '充值前余额',
    after_balance DECIMAL(10,2) NOT NULL COMMENT '充值后余额',
    recharge_type TINYINT NOT NULL COMMENT '充值类型: 1-现金充值, 2-微信支付, 3-支付宝, 4-银行卡, 5-补贴',
    payment_no VARCHAR(100) COMMENT '支付流水号',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-待支付, 1-已完成, 2-已取消, 3-已退款',
    recharge_user_id BIGINT COMMENT '充值操作人ID(前台充值时)',
    recharge_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '充值时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_recharge_no (recharge_no),
    INDEX idx_card_id (card_id),
    INDEX idx_user_id (user_id),
    INDEX idx_recharge_type (recharge_type),
    INDEX idx_recharge_time (recharge_time),
    FOREIGN KEY (card_id) REFERENCES meal_card(card_id),
    FOREIGN KEY (user_id) REFERENCES sys_user(user_id),
    FOREIGN KEY (recharge_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饭卡充值记录表';

-- 30. 订餐表 (order_info)
CREATE TABLE IF NOT EXISTS order_info (
    order_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    order_type TINYINT NOT NULL COMMENT '订单类型: 1-堂食, 2-打包, 3-外卖',
    order_date DATE NOT NULL COMMENT '订餐日期',
    meal_type TINYINT NOT NULL COMMENT '餐次: 1-早餐, 2-午餐, 3-晚餐, 4-夜宵',
    total_quantity INT DEFAULT 0 COMMENT '总份数',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '订单总金额',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    actual_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '实付金额',
    pay_type TINYINT COMMENT '支付方式: 1-饭卡, 2-微信, 3-支付宝, 4-现金',
    pay_status TINYINT DEFAULT 0 COMMENT '支付状态: 0-待支付, 1-已支付, 2-已退款',
    pay_time DATETIME COMMENT '支付时间',
    status TINYINT DEFAULT 0 COMMENT '订单状态: 0-待确认, 1-已确认, 2-制作中, 3-待取餐, 4-已完成, 5-已取消',
    confirm_user_id BIGINT COMMENT '确认人ID',
    confirm_time DATETIME COMMENT '确认时间',
    complete_time DATETIME COMMENT '完成时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_order_date (order_date),
    INDEX idx_status (status),
    INDEX idx_pay_status (pay_status),
    FOREIGN KEY (user_id) REFERENCES sys_user(user_id),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (confirm_user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订餐表';

-- 31. 订餐明细表 (order_detail)
CREATE TABLE IF NOT EXISTS order_detail (
    detail_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    dish_id BIGINT NOT NULL COMMENT '菜品ID',
    dish_name VARCHAR(100) NOT NULL COMMENT '菜品名称(冗余)',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL COMMENT '数量',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    actual_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_order_id (order_id),
    INDEX idx_dish_id (dish_id),
    FOREIGN KEY (order_id) REFERENCES order_info(order_id) ON DELETE CASCADE,
    FOREIGN KEY (dish_id) REFERENCES dish(dish_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订餐明细表';

-- 32. 就餐记录表 (meal_record)
CREATE TABLE IF NOT EXISTS meal_record (
    record_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    card_id BIGINT COMMENT '饭卡ID',
    order_id BIGINT COMMENT '订单ID',
    meal_type TINYINT NOT NULL COMMENT '餐次: 1-早餐, 2-午餐, 3-晚餐, 4-夜宵',
    meal_date DATE NOT NULL COMMENT '就餐日期',
    meal_time TIME NOT NULL COMMENT '就餐时间',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '消费金额',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    actual_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '实际金额',
    pay_type TINYINT COMMENT '支付方式',
    is_subsidy TINYINT DEFAULT 0 COMMENT '是否补贴: 0-否, 1-是',
    subsidy_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '补贴金额',
    operator_id BIGINT COMMENT '操作人ID(刷脸/刷卡时)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_user_id (user_id),
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_meal_date (meal_date),
    INDEX idx_meal_type (meal_type),
    INDEX idx_create_time (create_time),
    FOREIGN KEY (user_id) REFERENCES sys_user(user_id),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (card_id) REFERENCES meal_card(card_id),
    FOREIGN KEY (order_id) REFERENCES order_info(order_id),
    FOREIGN KEY (operator_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就餐记录表';

-- 33. 消费记录表 (consume_record)
CREATE TABLE IF NOT EXISTS consume_record (
    consume_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消费ID',
    consume_no VARCHAR(50) NOT NULL UNIQUE COMMENT '消费单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    card_id BIGINT NOT NULL COMMENT '饭卡ID',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    order_id BIGINT COMMENT '关联订单ID',
    consume_type TINYINT NOT NULL COMMENT '消费类型: 1-堂食, 2-订餐, 3-充值退款',
    before_balance DECIMAL(10,2) NOT NULL COMMENT '消费前余额',
    consume_amount DECIMAL(10,2) NOT NULL COMMENT '消费金额',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    actual_amount DECIMAL(10,2) NOT NULL COMMENT '实际扣减金额',
    after_balance DECIMAL(10,2) NOT NULL COMMENT '消费后余额',
    consume_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '消费时间',
    operator_id BIGINT COMMENT '操作人ID',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-正常, 2-已撤销',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(500) COMMENT '备注',
    INDEX idx_consume_no (consume_no),
    INDEX idx_user_id (user_id),
    INDEX idx_card_id (card_id),
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_consume_time (consume_time),
    FOREIGN KEY (user_id) REFERENCES sys_user(user_id),
    FOREIGN KEY (card_id) REFERENCES meal_card(card_id),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (order_id) REFERENCES order_info(order_id),
    FOREIGN KEY (operator_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消费记录表';

-- =============================================
-- 数据统计与分析模块表结构
-- =============================================

-- 34. 销售日报表 (sales_daily)
CREATE TABLE IF NOT EXISTS sales_daily (
    daily_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日报ID',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    stat_date DATE NOT NULL COMMENT '统计日期',
    total_orders INT DEFAULT 0 COMMENT '订单总数',
    total_customers INT DEFAULT 0 COMMENT '就餐人数',
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '销售总额',
    breakfast_orders INT DEFAULT 0 COMMENT '早餐订单数',
    breakfast_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '早餐销售额',
    lunch_orders INT DEFAULT 0 COMMENT '午餐订单数',
    lunch_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '午餐销售额',
    dinner_orders INT DEFAULT 0 COMMENT '晚餐订单数',
    dinner_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '晚餐销售额',
    night_orders INT DEFAULT 0 COMMENT '夜宵订单数',
    night_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '夜宵销售额',
    avg_order_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '平均客单价',
    max_order_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '最大订单金额',
    total_discount DECIMAL(12,2) DEFAULT 0.00 COMMENT '总优惠金额',
    total_subsidy DECIMAL(12,2) DEFAULT 0.00 COMMENT '总补贴金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_canteen_date (canteen_id, stat_date),
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_stat_date (stat_date),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售日报表';

-- 35. 菜品销售统计表 (dish_sales_stat)
CREATE TABLE IF NOT EXISTS dish_sales_stat (
    stat_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '统计ID',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    dish_id BIGINT NOT NULL COMMENT '菜品ID',
    stat_date DATE NOT NULL COMMENT '统计日期',
    meal_type TINYINT NOT NULL COMMENT '餐次',
    sales_quantity INT DEFAULT 0 COMMENT '销售数量',
    sales_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '销售金额',
    avg_rating DECIMAL(3,2) DEFAULT 0.00 COMMENT '平均评分',
    review_count INT DEFAULT 0 COMMENT '评价数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_dish_date_meal (canteen_id, dish_id, stat_date, meal_type),
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_dish_id (dish_id),
    INDEX idx_stat_date (stat_date),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (dish_id) REFERENCES dish(dish_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品销售统计表';

-- 36. 库存日报表 (inventory_daily)
CREATE TABLE IF NOT EXISTS inventory_daily (
    daily_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日报ID',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    warehouse_id BIGINT NOT NULL COMMENT '仓库ID',
    stat_date DATE NOT NULL COMMENT '统计日期',
    begin_quantity DECIMAL(10,2) DEFAULT 0.00 COMMENT '期初数量',
    begin_value DECIMAL(12,2) DEFAULT 0.00 COMMENT '期初金额',
    inbound_quantity DECIMAL(10,2) DEFAULT 0.00 COMMENT '入库数量',
    inbound_value DECIMAL(12,2) DEFAULT 0.00 COMMENT '入库金额',
    outbound_quantity DECIMAL(10,2) DEFAULT 0.00 COMMENT '出库数量',
    outbound_value DECIMAL(12,2) DEFAULT 0.00 COMMENT '出库金额',
    end_quantity DECIMAL(10,2) DEFAULT 0.00 COMMENT '期末数量',
    end_value DECIMAL(12,2) DEFAULT 0.00 COMMENT '期末金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_material_warehouse_date (material_id, warehouse_id, stat_date),
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_material_id (material_id),
    INDEX idx_warehouse_id (warehouse_id),
    INDEX idx_stat_date (stat_date),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (material_id) REFERENCES material(material_id),
    FOREIGN KEY (warehouse_id) REFERENCES warehouse(warehouse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存日报表';

-- 37. 采购统计表 (purchase_stat)
CREATE TABLE IF NOT EXISTS purchase_stat (
    stat_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '统计ID',
    canteen_id BIGINT NOT NULL COMMENT '食堂ID',
    supplier_id BIGINT COMMENT '供应商ID(为空则统计所有供应商)',
    stat_date DATE NOT NULL COMMENT '统计日期',
    stat_type TINYINT NOT NULL COMMENT '统计类型: 1-日报, 2-周报, 3-月报, 4-年报',
    total_orders INT DEFAULT 0 COMMENT '采购订单数',
    total_quantity DECIMAL(10,2) DEFAULT 0.00 COMMENT '采购总数量',
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '采购总金额',
    avg_order_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '平均订单金额',
    max_order_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '最大订单金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_canteen_id (canteen_id),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_stat_date (stat_date),
    INDEX idx_stat_type (stat_type),
    FOREIGN KEY (canteen_id) REFERENCES canteen_info(canteen_id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购统计表';

-- 38. 操作日志表 (sys_operation_log)
CREATE TABLE IF NOT EXISTS sys_operation_log (
    log_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT NOT NULL COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '用户名(冗余)',
    real_name VARCHAR(50) COMMENT '真实姓名(冗余)',
    module VARCHAR(100) NOT NULL COMMENT '操作模块',
    operation VARCHAR(100) NOT NULL COMMENT '操作类型',
    method VARCHAR(255) COMMENT '方法名',
    request_params TEXT COMMENT '请求参数',
    response_params TEXT COMMENT '响应参数',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    location VARCHAR(100) COMMENT '地理位置',
    browser VARCHAR(100) COMMENT '浏览器',
    os VARCHAR(100) COMMENT '操作系统',
    status TINYINT DEFAULT 1 COMMENT '操作状态: 0-失败, 1-成功',
    error_msg TEXT COMMENT '错误信息',
    execute_time BIGINT DEFAULT 0 COMMENT '执行时间(毫秒)',
    operate_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_module (module),
    INDEX idx_operation (operation),
    INDEX idx_operate_time (operate_time),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- =============================================
-- 初始化数据
-- =============================================

-- 插入默认食堂数据
INSERT INTO canteen_info (canteen_name, canteen_type, address, contact_person, contact_phone, business_hours, max_capacity, status) VALUES
('第一食堂', 1, 'A栋1楼', '张经理', '13800138001', '早餐: 7:00-9:00, 午餐: 11:30-13:30, 晚餐: 17:30-19:30', 500, 1),
('第二食堂', 2, 'B栋1楼', '李经理', '13800138002', '早餐: 6:30-8:30, 午餐: 11:00-13:00, 晚餐: 17:00-19:00', 800, 1);

-- 插入默认部门数据
INSERT INTO sys_dept (parent_id, dept_name, dept_code, dept_type, manager, phone, sort, status) VALUES
(0, '总公司', 'HQ001', 1, '王总', '010-88888888', 1, 1),
(1, '技术部', 'TECH001', 1, '张经理', '010-88888801', 1, 1),
(1, '市场部', 'MARKET001', 1, '李经理', '010-88888802', 2, 1),
(1, '人事部', 'HR001', 1, '王经理', '010-88888803', 3, 1),
(1, '财务部', 'FINANCE001', 1, '赵经理', '010-88888804', 4, 1);

-- 插入默认角色数据
INSERT INTO sys_role (role_name, role_code, description, sort, status) VALUES
('超级管理员', 'SUPER_ADMIN', '系统超级管理员,拥有所有权限', 1, 1),
('食堂管理员', 'CANTEEN_ADMIN', '食堂管理员,负责食堂日常管理', 2, 1),
('采购人员', 'PURCHASE_STAFF', '负责采购相关工作', 3, 1),
('仓库管理员', 'WAREHOUSE_STAFF', '负责库存管理', 4, 1),
('食堂工作人员', 'CANTEEN_STAFF', '食堂普通工作人员', 5, 1),
('就餐人员', 'DINER', '普通就餐人员', 6, 1);

-- 插入默认管理员用户 (密码: admin123, 使用BCrypt加密)
INSERT INTO sys_user (username, password, real_name, gender, phone, email, user_type, dept_id, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 1, '13800138000', 'admin@canteen.com', 1, 1, 1);

-- 为管理员分配超级管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 插入默认仓库数据
INSERT INTO warehouse (warehouse_name, warehouse_code, canteen_id, warehouse_type, location, capacity, status) VALUES
('原料库', 'WH001', 1, 1, 'A栋1楼西侧', 1000, 1),
('成品库', 'WH002', 1, 2, 'A栋1楼东侧', 500, 1),
('冷冻库', 'WH003', 1, 3, 'A栋1楼北侧', 200, 1),
('冷藏库', 'WH004', 1, 4, 'A栋1楼南侧', 300, 1);

-- 插入默认物料分类数据
INSERT INTO material_category (parent_id, category_name, category_code, sort, status) VALUES
(0, '粮食类', 'CAT001', 1, 1),
(0, '蔬菜类', 'CAT002', 2, 1),
(0, '肉类', 'CAT003', 3, 1),
(0, '水产品类', 'CAT004', 4, 1),
(0, '禽蛋类', 'CAT005', 5, 1),
(0, '调味品', 'CAT006', 6, 1),
(0, '食用油', 'CAT007', 7, 1),
(0, '饮料类', 'CAT008', 8, 1);

-- 插入默认物料数据
INSERT INTO material (material_name, material_code, category_id, unit, spec, min_stock, max_stock, warning_threshold, status) VALUES
('大米', 'MAT001', 1, '公斤', '东北大米', 100, 500, 50, 1),
('面粉', 'MAT002', 1, '公斤', '富强粉', 80, 400, 40, 1),
('大白菜', 'MAT003', 2, '公斤', '新鲜大白菜', 50, 200, 20, 1),
('西红柿', 'MAT004', 2, '公斤', '新鲜西红柿', 30, 100, 15, 1),
('猪肉', 'MAT005', 3, '公斤', '新鲜五花肉', 50, 200, 25, 1),
('鸡肉', 'MAT006', 3, '公斤', '新鲜鸡腿肉', 40, 150, 20, 1),
('鸡蛋', 'MAT007', 5, '公斤', '新鲜鸡蛋', 30, 100, 15, 1),
('豆油', 'MAT008', 7, '升', '5L桶装', 20, 80, 10, 1),
('酱油', 'MAT009', 6, '瓶', '500ml', 50, 150, 25, 1),
('食盐', 'MAT010', 6, '袋', '500g', 100, 300, 50, 1);

-- 插入默认菜品分类数据
INSERT INTO dish_category (parent_id, category_name, category_code, canteen_id, sort, status) VALUES
(0, '热菜', 'DISH001', 1, 1, 1),
(0, '凉菜', 'DISH002', 1, 2, 1),
(0, '主食', 'DISH003', 1, 3, 1),
(0, '汤类', 'DISH004', 1, 4, 1),
(0, '饮料', 'DISH005', 1, 5, 1);

-- 插入默认菜品数据
INSERT INTO dish (dish_name, dish_code, category_id, canteen_id, price, cost_price, unit, description, is_recommend, sort, status) VALUES
('红烧肉', 'DISH001', 1, 1, 18.00, 10.00, '份', '精选五花肉，慢火炖煮', 1, 1, 1),
('糖醋里脊', 'DISH002', 1, 1, 16.00, 9.00, '份', '外酥里嫩，酸甜可口', 1, 2, 1),
('宫保鸡丁', 'DISH003', 1, 1, 15.00, 8.00, '份', '花生香脆，鸡肉嫩滑', 0, 3, 1),
('西红柿炒蛋', 'DISH004', 1, 1, 10.00, 5.00, '份', '家常小炒，营养丰富', 0, 4, 1),
('凉拌黄瓜', 'DISH005', 2, 1, 6.00, 3.00, '份', '清爽开胃', 0, 1, 1),
('凉拌木耳', 'DISH006', 2, 1, 8.00, 4.00, '份', '营养健康', 0, 2, 1),
('米饭', 'DISH007', 3, 1, 2.00, 1.00, '碗', '东北大米', 0, 1, 1),
('馒头', 'DISH008', 3, 1, 1.00, 0.50, '个', '手工馒头', 0, 2, 1),
('紫菜蛋花汤', 'DISH009', 4, 1, 5.00, 2.00, '份', '营养美味', 0, 1, 1),
('酸辣汤', 'DISH010', 4, 1, 6.00, 3.00, '份', '开胃爽口', 0, 2, 1);

-- 插入默认系统配置数据
INSERT INTO sys_config (config_key, config_value, config_name, config_type, remark) VALUES
('system.name', '食堂管理系统', '系统名称', 1, '系统显示名称'),
('system.version', '1.0.0', '系统版本', 1, '当前系统版本'),
('system.copyright', 'Copyright © 2026 食堂管理系统', '版权信息', 1, '页面底部版权信息'),
('order.max_daily_limit', '-1', '每日订单限额', 2, '-1表示不限'),
('recharge.min_amount', '10', '最小充值金额', 2, '单位：元'),
('recharge.max_amount', '10000', '最大充值金额', 2, '单位：元'),
('card.initial_balance', '0', '新卡初始余额', 2, '单位：元'),
('meal.breakfast_start', '07:00', '早餐开始时间', 2, 'HH:mm格式'),
('meal.breakfast_end', '09:00', '早餐结束时间', 2, 'HH:mm格式'),
('meal.lunch_start', '11:30', '午餐开始时间', 2, 'HH:mm格式'),
('meal