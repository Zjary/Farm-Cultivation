-- 任务协作服务 (Task Collaboration Service)
CREATE DATABASE IF NOT EXISTS `farm_task` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `farm_task`;

-- 1. 农事任务主表
CREATE TABLE `task_info` (
  `task_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `task_no` varchar(50) NOT NULL COMMENT '任务编号',
  `task_name` varchar(100) NOT NULL COMMENT '任务名称',
  `task_type` varchar(20) NOT NULL COMMENT '任务类型（播种、施肥、灌溉、除草、喷药、采收等）',
  `plan_id` bigint(20) NOT NULL COMMENT '关联种植计划ID',
  `plot_id` bigint(20) NOT NULL COMMENT '地块ID',
  `executor_id` bigint(20) NOT NULL COMMENT '执行人ID',
  `executor_name` varchar(50) NOT NULL COMMENT '执行人姓名',
  `deadline` datetime DEFAULT NULL COMMENT '截止时间',
  `quality_standard` text COMMENT '质量标准',
  `status` char(1) DEFAULT '0' COMMENT '状态（0待领取 1执行中 2已完成 3已逾期 4待验收 5验收不通过）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`task_id`),
  UNIQUE KEY `idx_task_no` (`task_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农事任务信息表';

-- 2. 任务执行反馈表
CREATE TABLE `task_execution` (
  `execution_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `signin_time` datetime DEFAULT NULL COMMENT '签到时间',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `weather` varchar(50) DEFAULT NULL COMMENT '天气情况',
  `content` text COMMENT '执行内容',
  `usage_data` varchar(1000) DEFAULT NULL COMMENT '用量数据（JSON）',
  `photos` varchar(2000) DEFAULT NULL COMMENT '现场照片（JSON/URL数组）',
  `videos` varchar(2000) DEFAULT NULL COMMENT '现场视频（JSON/URL数组）',
  `status` char(1) DEFAULT '0' COMMENT '状态（0执行中 1已完成）',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`execution_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农事任务执行反馈表';

-- 3. 任务验收表
CREATE TABLE `task_inspection` (
  `inspection_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '验收ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `inspector_id` bigint(20) NOT NULL COMMENT '验收人ID',
  `inspector_name` varchar(50) NOT NULL COMMENT '验收人姓名',
  `score` int(3) DEFAULT NULL COMMENT '评分(0-100)',
  `inspection_opinion` varchar(500) DEFAULT NULL COMMENT '验收意见',
  `status` char(1) DEFAULT '0' COMMENT '状态（0通过 1不通过）',
  `inspection_time` datetime DEFAULT NULL COMMENT '验收时间',
  PRIMARY KEY (`inspection_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务验收记录表';

-- 4. 异常上报记录表
CREATE TABLE `task_anomaly` (
  `anomaly_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '异常ID',
  `task_id` bigint(20) DEFAULT NULL COMMENT '关联任务ID',
  `type` varchar(50) NOT NULL COMMENT '异常类型（病虫害、灾害、设备故障等）',
  `plot_id` bigint(20) NOT NULL COMMENT '地块ID',
  `reporter_id` bigint(20) NOT NULL COMMENT '上报人ID',
  `reporter_name` varchar(50) NOT NULL COMMENT '上报人姓名',
  `content` text NOT NULL COMMENT '异常内容描述',
  `photos` varchar(2000) DEFAULT NULL COMMENT '异常现场照片',
  `status` char(1) DEFAULT '0' COMMENT '处理状态（0待处理 1处理中 2已处理）',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`anomaly_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常上报记录表';
