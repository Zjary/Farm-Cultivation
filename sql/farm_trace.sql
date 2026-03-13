-- 溯源分析服务 (Traceability Analysis Service)
CREATE DATABASE IF NOT EXISTS `farm_trace` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `farm_trace`;

-- 1. 溯源明细主表
CREATE TABLE `trace_record` (
  `trace_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '溯源ID',
  `trace_no` varchar(50) NOT NULL COMMENT '溯源编号/批次号',
  `crop_id` bigint(20) NOT NULL COMMENT '作物ID',
  `crop_name` varchar(50) NOT NULL COMMENT '作物名称',
  `plan_id` bigint(20) NOT NULL COMMENT '种植计划ID',
  `plot_id` bigint(20) NOT NULL COMMENT '地块ID',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `trace_data` longtext COMMENT '全链路数据（JSON，包含播种、施肥、喷药、采收、入库等所有环节）',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`trace_id`),
  UNIQUE KEY `idx_trace_no` (`trace_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源明细表';

-- 2. 溯源报告表
CREATE TABLE `trace_report` (
  `report_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '报告ID',
  `trace_id` bigint(20) NOT NULL COMMENT '溯源ID',
  `report_name` varchar(100) NOT NULL COMMENT '报告名称',
  `report_url` varchar(500) DEFAULT NULL COMMENT 'PDF/图片下载地址',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '生成时间',
  PRIMARY KEY (`report_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源报告表';
