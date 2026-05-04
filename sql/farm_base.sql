-- 基础数据服务 (Basic Data Service)
CREATE DATABASE IF NOT EXISTS `farm_base` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `farm_base`;

-- 1. 地块表
CREATE TABLE `base_plot` (
  `plot_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '地块ID',
  `plot_no` varchar(50) NOT NULL COMMENT '地块编号',
  `location` varchar(255) DEFAULT NULL COMMENT '位置',
  `area` decimal(10,2) DEFAULT NULL COMMENT '面积(亩)',
  `center_lng` decimal(12,7) DEFAULT NULL COMMENT '中心点经度',
  `center_lat` decimal(12,7) DEFAULT NULL COMMENT '中心点纬度',
  `boundary_points` longtext DEFAULT NULL COMMENT '地块边界坐标JSON',
  `geo_json` longtext DEFAULT NULL COMMENT 'GeoJSON边界数据',
  `soil_type` varchar(50) DEFAULT NULL COMMENT '土壤类型',
  `fertility_level` varchar(20) DEFAULT NULL COMMENT '肥力等级',
  `status` char(1) DEFAULT '0' COMMENT '状态（0空闲 1种植中 2休耕）',
  `fill_color` varchar(20) DEFAULT '#67C23A' COMMENT '填充颜色',
  `stroke_color` varchar(20) DEFAULT '#3B8B1E' COMMENT '边框颜色',
  `fill_opacity` decimal(3,2) DEFAULT 0.45 COMMENT '填充透明度',
  `stroke_opacity` decimal(3,2) DEFAULT 0.90 COMMENT '边框透明度',
  `stroke_weight` int DEFAULT 2 COMMENT '边框宽度',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`plot_id`),
  UNIQUE KEY `idx_plot_no` (`plot_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地块信息表';

-- 2. 作物品种表
CREATE TABLE `base_crop` (
  `crop_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '作物ID',
  `crop_name` varchar(50) NOT NULL COMMENT '作物名称',
  `variety` varchar(50) DEFAULT NULL COMMENT '品种',
  `growth_cycle` int(11) DEFAULT NULL COMMENT '生长周期(天)',
  `crop_type` char(1) DEFAULT '0' COMMENT '类型（0普通作物 1种子/种苗）',
  `seed_batch_no` varchar(100) DEFAULT NULL COMMENT '种子批次号',
  `supplier_name` varchar(100) DEFAULT NULL COMMENT '供应商名称',
  `source_type` varchar(30) DEFAULT NULL COMMENT '来源类型（采购/自留/其他）',
  `purchase_date` datetime DEFAULT NULL COMMENT '采购日期',
  `purchase_quantity` decimal(12,2) DEFAULT NULL COMMENT '采购数量',
  `unit` varchar(20) DEFAULT NULL COMMENT '单位',
  `certificate_no` varchar(100) DEFAULT NULL COMMENT '合格证编号',
  `quarantine_no` varchar(100) DEFAULT NULL COMMENT '检疫证明编号',
  `suitable_condition` varchar(500) DEFAULT NULL COMMENT '适宜条件',
  `technical_points` text DEFAULT NULL COMMENT '技术要点',
  `status` char(1) DEFAULT '0' COMMENT '状态（0启用 1禁用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`crop_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作物/种子档案表';

-- 3. 员工扩展信息表 (关联 sys_user)
CREATE TABLE `base_employee` (
  `employee_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `employee_name` varchar(50) NOT NULL COMMENT '姓名',
  `gender` char(1) DEFAULT '0' COMMENT '性别（0男 1女 2未知）',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `department` varchar(50) DEFAULT NULL COMMENT '部门',
  `position` varchar(50) DEFAULT NULL COMMENT '职位',
  `status` char(1) DEFAULT '0' COMMENT '状态（0在职 1离职）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`employee_id`),
  UNIQUE KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工信息表';
