-- 文件服务 (File Service)
CREATE DATABASE IF NOT EXISTS `farm_file` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `farm_file`;

-- 1. 文件记录表
CREATE TABLE `sys_file` (
  `file_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `file_name` varchar(255) DEFAULT '' COMMENT '文件名称',
  `file_path` varchar(500) DEFAULT '' COMMENT '文件路径',
  `file_type` varchar(50) DEFAULT '' COMMENT '文件类型（JPG/PNG/MP4/PDF等）',
  `file_size` bigint(20) DEFAULT '0' COMMENT '文件大小',
  `business_type` varchar(50) DEFAULT '' COMMENT '业务类型（任务、计划、投入品等）',
  `business_id` bigint(20) DEFAULT NULL COMMENT '业务ID',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件记录表';
