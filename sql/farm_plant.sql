-- 种植计划服务 (Planting Plan Service)
CREATE DATABASE IF NOT EXISTS `farm_plant` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `farm_plant`;

-- 1. 种植计划主表
CREATE TABLE `plant_plan` (
  `plan_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `plan_no` varchar(50) NOT NULL COMMENT '计划编号',
  `plan_name` varchar(100) NOT NULL COMMENT '计划名称',
  `year` int(4) DEFAULT NULL COMMENT '年度',
  `season` varchar(20) DEFAULT NULL COMMENT '季度/批次',
  `plot_id` bigint(20) NOT NULL COMMENT '地块ID',
  `crop_id` bigint(20) NOT NULL COMMENT '作物ID',
  `seed_crop_id` bigint(20) DEFAULT NULL COMMENT '种子档案ID（关联 farm_base.base_crop.crop_id）',
  `expected_area` decimal(10,2) DEFAULT NULL COMMENT '预计面积(亩)',
  `expected_yield` decimal(10,2) DEFAULT NULL COMMENT '预计产量(kg)',
  `start_time` datetime DEFAULT NULL COMMENT '计划开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '计划结束时间',
  `status` char(1) DEFAULT '0' COMMENT '状态（0草稿 1审核中 2执行中 3已完成 4已驳回 5已归档 6已终止）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`plan_id`),
  UNIQUE KEY `idx_plan_no` (`plan_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='种植计划表';

-- 2. 采收记录表
CREATE TABLE `harvest_record` (
  `harvest_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '采收ID',
  `harvest_no` varchar(50) NOT NULL COMMENT '采收单号',
  `plan_id` bigint(20) NOT NULL COMMENT '种植计划ID',
  `plot_id` bigint(20) NOT NULL COMMENT '地块ID',
  `crop_id` bigint(20) NOT NULL COMMENT '作物ID',
  `seed_crop_id` bigint(20) NOT NULL COMMENT '种子档案ID',
  `harvest_date` datetime DEFAULT NULL COMMENT '采收日期',
  `harvester_id` bigint(20) DEFAULT NULL COMMENT '采收人ID',
  `harvester_name` varchar(50) DEFAULT NULL COMMENT '采收人姓名',
  `harvest_quantity` decimal(12,2) NOT NULL COMMENT '采收数量',
  `unit` varchar(20) DEFAULT 'kg' COMMENT '单位',
  `batch_no` varchar(100) DEFAULT NULL COMMENT '采收批次号',
  `quality_status` varchar(30) DEFAULT NULL COMMENT '质量状态',
  `status` char(1) DEFAULT '0' COMMENT '状态（0草稿 1已完成）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`harvest_id`),
  UNIQUE KEY `idx_harvest_no` (`harvest_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采收记录表';

-- 3. 计划审核表
CREATE TABLE `plant_plan_audit` (
  `audit_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '审核ID',
  `plan_id` bigint(20) NOT NULL COMMENT '计划ID',
  `audit_user_id` bigint(20) DEFAULT NULL COMMENT '审核人ID',
  `audit_user_name` varchar(50) DEFAULT NULL COMMENT '审核人姓名',
  `audit_status` char(1) DEFAULT '0' COMMENT '审核状态（1通过 2驳回）',
  `audit_opinion` varchar(500) DEFAULT NULL COMMENT '审核意见',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  PRIMARY KEY (`audit_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划审核记录表';

-- 4. 计划变更记录表
CREATE TABLE `plant_plan_change` (
  `change_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '变更ID',
  `plan_id` bigint(20) NOT NULL COMMENT '计划ID',
  `change_content` text COMMENT '变更内容',
  `change_reason` varchar(500) DEFAULT NULL COMMENT '变更原因',
  `status` char(1) DEFAULT '0' COMMENT '变更状态（0待审核 1已生效 2已驳回）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`change_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划变更记录表';
