-- 投入品服务 (Inputs Service)
CREATE DATABASE IF NOT EXISTS `farm_input` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `farm_input`;

-- 1. 投入品分类表
CREATE TABLE `input_category` (
  `category_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `category_name` varchar(50) NOT NULL COMMENT '分类名称',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父分类ID',
  `order_num` int(4) DEFAULT '0' COMMENT '显示顺序',
  `status` char(1) DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投入品分类表';

-- 2. 供应商表
CREATE TABLE `input_supplier` (
  `supplier_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
  `supplier_name` varchar(100) NOT NULL COMMENT '供应商名称',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `qualification` varchar(500) DEFAULT NULL COMMENT '资质信息',
  `rating` int(1) DEFAULT '5' COMMENT '供应商评级(1-5星)',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1禁用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 3. 投入品目录表
CREATE TABLE `input_catalog` (
  `catalog_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '目录ID',
  `catalog_name` varchar(100) NOT NULL COMMENT '投入品名称',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `spec` varchar(50) DEFAULT NULL COMMENT '规格',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `manufacturer` varchar(100) DEFAULT NULL COMMENT '生产厂家',
  `shelf_life` int(11) DEFAULT NULL COMMENT '保质期(天)',
  `safety_standard` varchar(200) DEFAULT NULL COMMENT '安全标准',
  `status` char(1) DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`catalog_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投入品目录表';

-- 4. 投入品库存表
CREATE TABLE `input_inventory` (
  `inventory_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '库存ID',
  `catalog_id` bigint(20) NOT NULL COMMENT '投入品目录ID',
  `supplier_id` bigint(20) NOT NULL COMMENT '供应商ID',
  `batch_no` varchar(50) NOT NULL COMMENT '批次号',
  `quantity` decimal(12,2) DEFAULT '0.00' COMMENT '库存数量',
  `min_stock` decimal(12,2) DEFAULT '0.00' COMMENT '最低库存预警值',
  `unit_price` decimal(10,2) DEFAULT '0.00' COMMENT '单价',
  `expiry_date` date DEFAULT NULL COMMENT '过期日期',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`inventory_id`),
  UNIQUE KEY `idx_catalog_supplier_batch` (`catalog_id`,`supplier_id`,`batch_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投入品库存表';

-- 5. 投入品库存流水表 (入库/出库记录)
CREATE TABLE `input_stock_record` (
  `record_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `inventory_id` bigint(20) NOT NULL COMMENT '库存ID',
  `type` char(1) NOT NULL COMMENT '类型（0入库 1出库）',
  `quantity` decimal(12,2) NOT NULL COMMENT '数量',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `purpose` varchar(200) DEFAULT NULL COMMENT '用途',
  `task_id` bigint(20) DEFAULT NULL COMMENT '关联任务ID',
  `create_time` datetime DEFAULT NULL COMMENT '操作时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投入品库存流水表';

-- 6. 投入品使用记录表 (溯源用)
CREATE TABLE `input_usage_record` (
  `usage_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '使用ID',
  `inventory_id` bigint(20) NOT NULL COMMENT '库存ID',
  `plot_id` bigint(20) NOT NULL COMMENT '地块ID',
  `crop_id` bigint(20) NOT NULL COMMENT '作物ID',
  `plan_id` bigint(20) NOT NULL COMMENT '种植计划ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `usage_quantity` decimal(12,2) NOT NULL COMMENT '使用数量',
  `usage_time` datetime DEFAULT NULL COMMENT '使用时间',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) DEFAULT NULL COMMENT '操作人姓名',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`usage_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投入品使用记录表';
