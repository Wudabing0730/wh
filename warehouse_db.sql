-- ============================================================
-- 仓库管理系统 数据库建表脚本
-- 数据库：MySQL 8.0
-- 字符集：utf8mb4
-- 排序规则：utf8mb4_general_ci
-- ============================================================

CREATE DATABASE IF NOT EXISTS warehouse_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE warehouse_db;

-- ============================================================
-- 1. 用户与权限相关表
-- ============================================================

-- 角色表
CREATE TABLE t_role (
  role_id       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID，主键，自增',
  role_name      VARCHAR(50)  NOT NULL COMMENT '角色名称',
  role_desc      VARCHAR(200) NULL     COMMENT '角色描述',
  status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (role_id),
  UNIQUE KEY uk_role_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色表';

-- 权限表
CREATE TABLE t_permission (
  permission_id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '权限ID，主键，自增',
  permission_code VARCHAR(80)  NOT NULL COMMENT '权限编码',
  permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
  resource_type   VARCHAR(20)  NOT NULL COMMENT '资源类型：menu/button/api',
  parent_id       BIGINT       NULL     COMMENT '父权限ID',
  status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  PRIMARY KEY (permission_id),
  UNIQUE KEY uk_permission_code (permission_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='权限表';

-- 角色-权限关联表
CREATE TABLE t_role_permission (
  id             BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键，自增',
  role_id        BIGINT NOT NULL COMMENT '角色ID，外键引用t_role',
  permission_id  BIGINT NOT NULL COMMENT '权限ID，外键引用t_permission',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_permission (role_id, permission_id),
  KEY idx_role_id (role_id),
  KEY idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色-权限关联表';

-- 用户表
CREATE TABLE t_user (
  user_id      BIGINT        NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键，自增',
  username     VARCHAR(50)   NOT NULL COMMENT '用户名',
  password     VARCHAR(128)  NOT NULL COMMENT '密码（SHA-256加密）',
  real_name    VARCHAR(50)   NOT NULL COMMENT '真实姓名',
  phone        VARCHAR(20)   NULL     COMMENT '手机号',
  email        VARCHAR(100)  NULL     COMMENT '邮箱',
  salt         VARCHAR(64)   NOT NULL COMMENT '密码盐值',
  status       TINYINT       NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time  DATETIME      NULL     COMMENT '更新时间',
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户信息表';

-- 用户-角色关联表
CREATE TABLE t_user_role (
  id       BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键，自增',
  user_id  BIGINT NOT NULL COMMENT '用户ID，外键引用t_user',
  role_id  BIGINT NOT NULL COMMENT '角色ID，外键引用t_role',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_role (user_id, role_id),
  KEY idx_user_id (user_id),
  KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户-角色关联表';

-- 操作日志表
CREATE TABLE t_operation_log (
  log_id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID，主键，自增',
  user_id       BIGINT       NOT NULL COMMENT '操作用户ID，外键引用t_user',
  operation     VARCHAR(200) NOT NULL COMMENT '操作描述',
  module        VARCHAR(50)  NOT NULL COMMENT '所属模块',
  ip_address    VARCHAR(50)  NULL     COMMENT '操作IP地址',
  operate_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (log_id),
  KEY idx_user_id (user_id),
  KEY idx_operate_time (operate_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';

-- ============================================================
-- 2. 基础资料相关表
-- ============================================================

-- 产品类别表
CREATE TABLE t_product_category (
  category_id   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '类别ID，主键，自增',
  category_name VARCHAR(50) NOT NULL COMMENT '类别名称',
  parent_id     BIGINT      NULL     COMMENT '父类别ID',
  sort_order    INT         NULL     COMMENT '排序号',
  status        TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  PRIMARY KEY (category_id),
  UNIQUE KEY uk_category_name (category_name),
  KEY idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='产品类别表';

-- 库位信息表
CREATE TABLE t_warehouse_location (
  location_id   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '库位ID，主键，自增',
  location_code VARCHAR(30) NOT NULL COMMENT '库位编码',
  location_name VARCHAR(50) NOT NULL COMMENT '库位名称',
  zone          VARCHAR(30) NULL     COMMENT '存储区域',
  status        TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  PRIMARY KEY (location_id),
  UNIQUE KEY uk_location_code (location_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='库位信息表';

-- 产品信息表
CREATE TABLE t_product (
  product_id        BIGINT          NOT NULL AUTO_INCREMENT COMMENT '产品ID，主键，自增',
  product_code      VARCHAR(30)     NOT NULL COMMENT '产品编码',
  product_name      VARCHAR(100)    NOT NULL COMMENT '产品名称',
  category_id       BIGINT          NOT NULL COMMENT '类别ID，外键引用t_product_category',
  unit               VARCHAR(20)     NOT NULL COMMENT '计量单位：个/箱/件等',
  spec               VARCHAR(100)    NULL     COMMENT '规格型号',
  upper_limit        DECIMAL(12,2)   NULL     COMMENT '库存上警戒限',
  lower_limit        DECIMAL(12,2)   NULL     COMMENT '库存下警戒限',
  default_location_id BIGINT         NULL     COMMENT '默认库位ID，外键引用t_warehouse_location',
  status             TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
  create_time        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time        DATETIME        NULL     COMMENT '更新时间',
  PRIMARY KEY (product_id),
  UNIQUE KEY uk_product_code (product_code),
  KEY idx_category_id (category_id),
  KEY idx_default_location_id (default_location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='产品信息表';

-- ============================================================
-- 3. 库存与业务单据表
-- ============================================================

-- 库存台账表
CREATE TABLE t_stock (
  stock_id         BIGINT         NOT NULL AUTO_INCREMENT COMMENT '库存ID，主键，自增',
  product_id       BIGINT         NOT NULL COMMENT '产品ID，外键引用t_product',
  quantity          DECIMAL(12,2)  NOT NULL DEFAULT 0 COMMENT '当前库存数量',
  location_id      BIGINT         NULL     COMMENT '库位ID，外键引用t_warehouse_location',
  last_update_time DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (stock_id),
  UNIQUE KEY uk_product_id (product_id),
  KEY idx_location_id (location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='库存台账表';

-- 入库单据表
CREATE TABLE t_inbound_order (
  order_id           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '入库单ID，主键，自增',
  order_no           VARCHAR(30)    NOT NULL COMMENT '入库单号',
  product_id         BIGINT         NOT NULL COMMENT '产品ID，外键引用t_product',
  quantity            DECIMAL(12,2)  NOT NULL COMMENT '入库数量',
  unit_price          DECIMAL(12,2)  NULL     COMMENT '单价',
  supplier            VARCHAR(100)  NULL     COMMENT '供应商/采购部门',
  operator_id         BIGINT         NOT NULL COMMENT '操作人ID，外键引用t_user',
  confirm_operator_id BIGINT         NULL     COMMENT '审核人ID，外键引用t_user',
  order_time          DATETIME       NOT NULL COMMENT '单据日期',
  confirm_time        DATETIME       NULL     COMMENT '审核日期',
  status              TINYINT        NOT NULL DEFAULT 0 COMMENT '状态：0-待审核 1-已审核 2-已拒绝',
  remark              VARCHAR(200)  NULL     COMMENT '备注',
  PRIMARY KEY (order_id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_product_id (product_id),
  KEY idx_operator_id (operator_id),
  KEY idx_confirm_operator_id (confirm_operator_id),
  KEY idx_order_time (order_time),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='入库单据表';

-- 出库单据表
CREATE TABLE t_outbound_order (
  order_id           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '出库单ID，主键，自增',
  order_no           VARCHAR(30)    NOT NULL COMMENT '出库单号',
  product_id         BIGINT         NOT NULL COMMENT '产品ID，外键引用t_product',
  quantity            DECIMAL(12,2)  NOT NULL COMMENT '出库数量',
  unit_price          DECIMAL(12,2)  NULL     COMMENT '单价',
  department          VARCHAR(100)  NULL     COMMENT '领用部门/销售部门',
  applicant           VARCHAR(50)   NULL     COMMENT '申请人',
  operator_id         BIGINT         NOT NULL COMMENT '操作人ID，外键引用t_user',
  confirm_operator_id BIGINT         NULL     COMMENT '审核人ID，外键引用t_user',
  order_time          DATETIME       NOT NULL COMMENT '单据日期',
  confirm_time        DATETIME       NULL     COMMENT '审核日期',
  status              TINYINT        NOT NULL DEFAULT 0 COMMENT '状态：0-待审核 1-已审核 2-已拒绝',
  remark              VARCHAR(200)  NULL     COMMENT '备注',
  PRIMARY KEY (order_id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_product_id (product_id),
  KEY idx_operator_id (operator_id),
  KEY idx_confirm_operator_id (confirm_operator_id),
  KEY idx_order_time (order_time),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='出库单据表';

-- 借出还库记录表
CREATE TABLE t_borrow_record (
  record_id            BIGINT         NOT NULL AUTO_INCREMENT COMMENT '借出记录ID，主键，自增',
  record_no            VARCHAR(30)    NOT NULL COMMENT '借条编号',
  product_id           BIGINT         NOT NULL COMMENT '产品ID，外键引用t_product',
  quantity              DECIMAL(12,2)  NOT NULL COMMENT '借出数量',
  borrower              VARCHAR(50)   NOT NULL COMMENT '借用人/部门',
  borrow_date           DATE          NOT NULL COMMENT '借出日期',
  expected_return_date  DATE          NOT NULL COMMENT '预计归还日期',
  actual_return_date     DATE          NULL     COMMENT '实际归还日期',
  return_quantity        DECIMAL(12,2) NULL     COMMENT '归还数量',
  operator_id           BIGINT         NOT NULL COMMENT '操作人ID，外键引用t_user',
  status                TINYINT        NOT NULL DEFAULT 0 COMMENT '状态：0-借出中 1-已归还 2-部分归还',
  remark                VARCHAR(200)  NULL     COMMENT '备注',
  PRIMARY KEY (record_id),
  UNIQUE KEY uk_record_no (record_no),
  KEY idx_product_id (product_id),
  KEY idx_operator_id (operator_id),
  KEY idx_borrower (borrower),
  KEY idx_status (status),
  KEY idx_expected_return_date (expected_return_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='借出还库记录表';

-- 盘点记录表
CREATE TABLE t_inventory_check (
  check_id        BIGINT         NOT NULL AUTO_INCREMENT COMMENT '盘点ID，主键，自增',
  check_no        VARCHAR(30)    NOT NULL COMMENT '盘点单号',
  product_id      BIGINT         NOT NULL COMMENT '产品ID，外键引用t_product',
  book_quantity   DECIMAL(12,2)  NOT NULL COMMENT '账面数量',
  actual_quantity DECIMAL(12,2)  NOT NULL COMMENT '实盘数量',
  diff_quantity   DECIMAL(12,2)  NOT NULL COMMENT '盈亏数量(=actual-book)',
  operator_id    BIGINT         NOT NULL COMMENT '盘点人ID，外键引用t_user',
  check_date     DATE           NOT NULL COMMENT '盘点日期',
  status          TINYINT        NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-已调整 2-已取消',
  remark          VARCHAR(200)  NULL     COMMENT '备注',
  PRIMARY KEY (check_id),
  UNIQUE KEY uk_check_no (check_no),
  KEY idx_product_id (product_id),
  KEY idx_operator_id (operator_id),
  KEY idx_check_date (check_date),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='盘点记录表';

-- ============================================================
-- 4. 外键约束
-- ============================================================

ALTER TABLE t_user_role
  ADD CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES t_user(user_id),
  ADD CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES t_role(role_id);

ALTER TABLE t_role_permission
  ADD CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id) REFERENCES t_role(role_id),
  ADD CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_id) REFERENCES t_permission(permission_id);

ALTER TABLE t_permission
  ADD CONSTRAINT fk_permission_parent FOREIGN KEY (parent_id) REFERENCES t_permission(permission_id);

ALTER TABLE t_operation_log
  ADD CONSTRAINT fk_operation_log_user FOREIGN KEY (user_id) REFERENCES t_user(user_id);

ALTER TABLE t_product_category
  ADD CONSTRAINT fk_product_category_parent FOREIGN KEY (parent_id) REFERENCES t_product_category(category_id);

ALTER TABLE t_product
  ADD CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES t_product_category(category_id),
  ADD CONSTRAINT fk_product_location FOREIGN KEY (default_location_id) REFERENCES t_warehouse_location(location_id);

ALTER TABLE t_stock
  ADD CONSTRAINT fk_stock_product FOREIGN KEY (product_id) REFERENCES t_product(product_id),
  ADD CONSTRAINT fk_stock_location FOREIGN KEY (location_id) REFERENCES t_warehouse_location(location_id);

ALTER TABLE t_inbound_order
  ADD CONSTRAINT fk_inbound_product FOREIGN KEY (product_id) REFERENCES t_product(product_id),
  ADD CONSTRAINT fk_inbound_operator FOREIGN KEY (operator_id) REFERENCES t_user(user_id),
  ADD CONSTRAINT fk_inbound_confirm_operator FOREIGN KEY (confirm_operator_id) REFERENCES t_user(user_id);

ALTER TABLE t_outbound_order
  ADD CONSTRAINT fk_outbound_product FOREIGN KEY (product_id) REFERENCES t_product(product_id),
  ADD CONSTRAINT fk_outbound_operator FOREIGN KEY (operator_id) REFERENCES t_user(user_id),
  ADD CONSTRAINT fk_outbound_confirm_operator FOREIGN KEY (confirm_operator_id) REFERENCES t_user(user_id);

ALTER TABLE t_borrow_record
  ADD CONSTRAINT fk_borrow_product FOREIGN KEY (product_id) REFERENCES t_product(product_id),
  ADD CONSTRAINT fk_borrow_operator FOREIGN KEY (operator_id) REFERENCES t_user(user_id);

ALTER TABLE t_inventory_check
  ADD CONSTRAINT fk_check_product FOREIGN KEY (product_id) REFERENCES t_product(product_id),
  ADD CONSTRAINT fk_check_operator FOREIGN KEY (operator_id) REFERENCES t_user(user_id);

-- ============================================================
-- 5. 初始数据
-- ============================================================

-- 角色初始数据
INSERT IGNORE INTO t_role (role_id, role_name, role_desc, status) VALUES
(1, '系统管理员', '拥有系统全部权限的管理角色', 1),
(2, '仓库管理员', '负责仓库日常出入库及盘点管理', 1),
(3, '采购人员',   '负责产品采购及入库操作', 1),
(4, '销售人员',   '负责产品销售及出库操作', 1),
(5, '借用人员',   '负责产品借用与归还操作', 1),
(6, '管理层',     '查看库存报表和统计数据', 1);

-- 权限初始数据
INSERT IGNORE INTO t_permission (permission_id, permission_code, permission_name, resource_type, parent_id, status) VALUES
-- 系统管理模块
(101, 'sys:user:list',     '用户列表',     'menu',   NULL, 1),
(102, 'sys:user:add',      '新增用户',     'button', 101,  1),
(103, 'sys:user:edit',      '编辑用户',     'button', 101,  1),
(104, 'sys:user:delete',    '删除用户',     'button', 101,  1),
(105, 'sys:role:list',      '角色列表',     'menu',   NULL, 1),
(106, 'sys:role:add',       '新增角色',     'button', 105,  1),
(107, 'sys:role:edit',      '编辑角色',     'button', 105,  1),
(108, 'sys:log:list',       '操作日志',     'menu',   NULL, 1),
(109, 'sys:backup',          '数据备份恢复', 'menu',   NULL, 1),
-- 基础资料管理模块
(201, 'base:product:list',     '产品信息列表', 'menu',   NULL, 1),
(202, 'base:product:add',      '新增产品',     'button', 201,  1),
(203, 'base:product:edit',     '编辑产品',     'button', 201,  1),
(204, 'base:product:delete',   '删除产品',     'button', 201,  1),
(205, 'base:stock:init',       '初始库存设置', 'menu',   NULL, 1),
(206, 'base:alert:set',        '警戒限设置',   'menu',   NULL, 1),
(207, 'base:category:list',    '类别维护',     'menu',   NULL, 1),
(208, 'base:location:list',    '库位维护',     'menu',   NULL, 1),
-- 入库管理模块
(301, 'inbound:order:list',    '入库单列表',   'menu',   NULL, 1),
(302, 'inbound:order:add',     '填写入库单',   'button', 301,  1),
(303, 'inbound:order:confirm', '入库审核确认', 'button', 301,  1),
(304, 'inbound:record:list',   '入库记录维护', 'menu',   NULL, 1),
-- 出库管理模块
(401, 'outbound:order:list',    '出库单列表',   'menu',   NULL, 1),
(402, 'outbound:order:add',     '填写出库单',   'button', 401,  1),
(403, 'outbound:order:confirm', '出库审核确认', 'button', 401,  1),
(404, 'outbound:record:list',   '出库记录维护', 'menu',   NULL, 1),
-- 借出还库管理模块
(501, 'borrow:record:list',      '借条登记',     'menu',   NULL, 1),
(502, 'borrow:confirm',          '借出确认',     'button', 501,  1),
(503, 'borrow:return',           '归还登记',     'button', 501,  1),
(504, 'borrow:unreturned:list',   '未还记录查询', 'menu',   NULL, 1),
-- 盘库管理模块
(601, 'check:task:list',    '盘点任务设置',   'menu',   NULL, 1),
(602, 'check:input',         '实盘数量录入',   'button', 601,  1),
(603, 'check:process',      '盈亏处理',       'button', 601,  1),
(604, 'check:report',        '月/年库存反映',  'menu',   NULL, 1),
-- 查询报表管理模块
(701, 'query:inbound',    '入库情况查询',   'menu',   NULL, 1),
(702, 'query:outbound',   '出库情况查询',   'menu',   NULL, 1),
(703, 'query:stock',       '当前库存查询',   'menu',   NULL, 1),
(704, 'query:detail',      '产品/单据/时间查询', 'menu', NULL, 1),
(705, 'query:report',      '库存报表打印',   'menu',   NULL, 1);

-- 角色-权限关联（系统管理员：全部权限）
INSERT IGNORE INTO t_role_permission (role_id, permission_id) VALUES
(1, 101),(1, 102),(1, 103),(1, 104),(1, 105),(1, 106),(1, 107),(1, 108),(1, 109),
(1, 201),(1, 202),(1, 203),(1, 204),(1, 205),(1, 206),(1, 207),(1, 208),
(1, 301),(1, 302),(1, 303),(1, 304),
(1, 401),(1, 402),(1, 403),(1, 404),
(1, 501),(1, 502),(1, 503),(1, 504),
(1, 601),(1, 602),(1, 603),(1, 604),
(1, 701),(1, 702),(1, 703),(1, 704),(1, 705);

-- 仓库管理员权限
INSERT IGNORE INTO t_role_permission (role_id, permission_id) VALUES
(2, 201),(2, 202),(2, 203),(2, 205),(2, 206),(2, 207),(2, 208),
(2, 301),(2, 302),(2, 303),(2, 304),
(2, 401),(2, 402),(2, 403),(2, 404),
(2, 501),(2, 502),(2, 503),(2, 504),
(2, 601),(2, 602),(2, 603),(2, 604),
(2, 701),(2, 702),(2, 703),(2, 704),(2, 705);

-- 采购人员权限
INSERT IGNORE INTO t_role_permission (role_id, permission_id) VALUES
(3, 201),(3, 301),(3, 302),(3, 303),(3, 304),(3, 701),(3, 704);

-- 销售人员权限
INSERT IGNORE INTO t_role_permission (role_id, permission_id) VALUES
(4, 201),(4, 401),(4, 402),(4, 403),(4, 404),(4, 702),(4, 704);

-- 借用人员权限
INSERT IGNORE INTO t_role_permission (role_id, permission_id) VALUES
(5, 501),(5, 502),(5, 503),(5, 504);

-- 管理层权限（只读查询报表）
INSERT IGNORE INTO t_role_permission (role_id, permission_id) VALUES
(6, 701),(6, 702),(6, 703),(6, 704),(6, 705),(6, 604);

-- 角色对应账号（密码统一为 admin123，SHA-256 哈希一致）
-- 使用 INSERT IGNORE 确保可重复执行
INSERT IGNORE INTO t_user (user_id, username, password, real_name, phone, email, salt, status) VALUES
(1, 'admin', '5b1338a48d6836990653a949b70e1722dcbff38d05f2e7c20f208006c29d76d0', '系统管理员', '13800000001', 'admin@warehouse.com', 'default_salt_2026', 1),
(2, 'warehouse', '5b1338a48d6836990653a949b70e1722dcbff38d05f2e7c20f208006c29d76d0', '仓库管理员', '13800000002', 'warehouse@warehouse.com', 'default_salt_2026', 1),
(3, 'purchaser', '5b1338a48d6836990653a949b70e1722dcbff38d05f2e7c20f208006c29d76d0', '采购人员', '13800000003', 'purchaser@warehouse.com', 'default_salt_2026', 1),
(4, 'sales', '5b1338a48d6836990653a949b70e1722dcbff38d05f2e7c20f208006c29d76d0', '销售人员', '13800000004', 'sales@warehouse.com', 'default_salt_2026', 1),
(5, 'borrower', '5b1338a48d6836990653a949b70e1722dcbff38d05f2e7c20f208006c29d76d0', '借用人员', '13800000005', 'borrower@warehouse.com', 'default_salt_2026', 1),
(6, 'manager', '5b1338a48d6836990653a949b70e1722dcbff38d05f2e7c20f208006c29d76d0', '管理层', '13800000006', 'manager@warehouse.com', 'default_salt_2026', 1);

INSERT IGNORE INTO t_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5),
(6, 6);

-- 产品类别初始数据
INSERT IGNORE INTO t_product_category (category_id, category_name, parent_id, sort_order, status) VALUES
(1, '电子元器件', NULL, 1, 1),
(2, '机械零部件', NULL, 2, 1),
(3, '办公用品',   NULL, 3, 1),
(4, '电阻',       1,   1, 1),
(5, '电容',       1,   2, 1),
(6, '轴承',       2,   1, 1),
(7, '齿轮',       2,   2, 1),
(8, '打印纸',     3,   1, 1),
(9, '墨盒',       3,   2, 1);

-- 库位初始数据
INSERT IGNORE INTO t_warehouse_location (location_id, location_code, location_name, zone, status) VALUES
(1, 'A-01-01', 'A区1排1层', 'A区', 1),
(2, 'A-01-02', 'A区1排2层', 'A区', 1),
(3, 'A-02-01', 'A区2排1层', 'A区', 1),
(4, 'B-01-01', 'B区1排1层', 'B区', 1),
(5, 'B-01-02', 'B区1排2层', 'B区', 1),
(6, 'C-01-01', 'C区1排1层', 'C区', 1);

-- 产品初始数据
INSERT IGNORE INTO t_product (product_id, product_code, product_name, category_id, unit, spec, upper_limit, lower_limit, default_location_id, status) VALUES
(1, 'DZQ-001', '10kΩ电阻',         4, '个', '0603/10kΩ/1%',   100000, 1000,  1, 1),
(2, 'DZQ-002', '100μF电容',        5, '个', '0805/100μF/16V', 50000,  500,   2, 1),
(3, 'JXL-001', '6205轴承',         6, '个', '25×52×15mm',     1000,   50,    4, 1),
(4, 'JXL-002', 'M1.5齿轮',         7, '件', 'M1.5/Z20',       2000,   100,   5, 1),
(5, 'BGP-001', 'A4打印纸',         8, '箱', '70g/500张',       500,    20,    6, 1),
(6, 'BGP-002', '惠普墨盒',         9, '个', 'CF258A',          100,    5,     6, 1),
(7, 'DZQ-003', '1N4148稳压二极管',  4, '个', 'DO-35/100V/200mA', 80000, 500, 1, 1),
(8, 'JXL-003', 'TC4×8油封',        6, '个', '40×62×8mm/NBR',  2000,  30,   4, 1),
(9, 'BGP-003', 'A4文件夹',          8, '个', 'PP/3寸/蓝色',     1000,  50,   6, 1);

-- 库存初始数据
INSERT IGNORE INTO t_stock (stock_id, product_id, quantity, location_id) VALUES
(1, 1, 50000.00, 1),
(2, 2, 20000.00, 2),
(3, 3, 500.00,   4),
(4, 4, 800.00,   5),
(5, 5, 200.00,   6),
(6, 6, 30.00,    6),
(7, 7, 35000.00, 1),
(8, 8, 300.00,   4),
(9, 9, 150.00,   6);

-- ============================================================
-- 6. 演示测试数据（入库/出库/借用/盘点）
-- ============================================================

-- 入库订单
INSERT IGNORE INTO t_inbound_order (order_id, order_no, product_id, quantity, unit_price, supplier, operator_id, order_time, confirm_time, status, remark) VALUES
(1, 'IN20260620161637', 1, 1.00,    2.00,  NULL,            1, '2026-06-20 16:16:37', NULL,                   0, NULL),
(2, 'IN20260615001',    2, 2000.00, 0.85,  '深圳华强电子',  1, '2026-06-15 10:00:00', '2026-06-15 14:00:00', 1, '电容补货入库'),
(3, 'IN20260618001',    3, 100.00,  12.50, '杭州轴承厂',    2, '2026-06-18 09:30:00', NULL,                   0, '轴承采购'),
(4, 'IN20260618002',    4, 50.00,   3.20,  '宁波五金城',    1, '2026-06-18 14:00:00', '2026-06-19 09:00:00', 1, '齿轮入库'),
(5, 'IN20260619001',    5, 30.00,   85.00, '得力文具',      3, '2026-06-19 11:00:00', NULL,                   0, 'A4纸补货'),
(6, 'IN20260620001',    7, 500.00,  0.12,  '深圳华强电子',  2, '2026-06-20 08:00:00', NULL,                   2, '单价不匹配已拒绝');

-- 出库订单
INSERT IGNORE INTO t_outbound_order (order_id, order_no, product_id, quantity, unit_price, department, applicant, operator_id, order_time, confirm_time, status, remark) VALUES
(1, 'OUT20260620161647', 1, 3.00,    3.00,  NULL,       NULL,     1, '2026-06-20 16:16:47', NULL,                   0, NULL),
(2, 'OUT20260616001',    1, 1000.00, 0.05,  '研发部',   '张工',   1, '2026-06-16 10:00:00', '2026-06-16 15:00:00', 1, '阻容项目领用'),
(3, 'OUT20260618001',    2, 500.00,  1.20,  '生产部',   '李主管', 4, '2026-06-18 08:00:00', NULL,                   0, '电容备料'),
(4, 'OUT20260619001',    6, 5.00,    180.00,'行政部',   '王秘书', 2, '2026-06-19 14:00:00', '2026-06-19 16:00:00', 1, '打印机耗材'),
(5, 'OUT20260619002',    5, 10.00,   95.00, '设计部',   '刘设计', 4, '2026-06-19 15:00:00', NULL,                   0, '图纸打印用纸'),
(6, 'OUT20260620001',    3, 20.00,   15.00, '设备部',   '陈工',   3, '2026-06-20 09:00:00', NULL,                   2, '库存不足已拒绝');

-- 借出还库记录
INSERT IGNORE INTO t_borrow_record (record_id, record_no, product_id, quantity, borrower, borrow_date, expected_return_date, actual_return_date, return_quantity, operator_id, status, remark) VALUES
(1, 'BR202606201557', 2, 2.00,   '11',            '2026-06-20', '2026-06-25', NULL,         NULL,   1, 0, NULL),
(2, 'BR20260610001',  1, 500.00, '研发部/张工',   '2026-06-10', '2026-06-17', NULL,         NULL,   1, 0, '项目测试借用'),
(3, 'BR20260612001',  6, 3.00,   '行政部/王秘书', '2026-06-12', '2026-06-14', '2026-06-14', 3.00,   2, 1, '会议打印已归还'),
(4, 'BR20260614001',  4, 10.00,  '生产部/赵组长', '2026-06-14', '2026-06-20', '2026-06-18', 5.00,   4, 2, '部分归还剩余继续使用'),
(5, 'BR20260615001',  5, 5.00,   '设计部/刘设计', '2026-06-15', '2026-06-17', NULL,         NULL,   2, 0, '逾期未还');

-- 盘点记录
INSERT IGNORE INTO t_inventory_check (check_id, check_no, product_id, book_quantity, actual_quantity, diff_quantity, operator_id, check_date, status, remark) VALUES
(1, 'CHK20260616001', 1, 50000.00, 49800.00, -200.00, 2, '2026-06-16', 1, '盘亏200个，已调整台账'),
(2, 'CHK20260618001', 2, 20000.00, 20000.00,  0.00,   2, '2026-06-18', 0, '库存相符，待确认'),
(3, 'CHK20260619001', 6, 30.00,    25.00,     -5.00,  2, '2026-06-19', 0, '盘亏5个，待核查原因');