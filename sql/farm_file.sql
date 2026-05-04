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

-- 2. 统一附件文件主表
CREATE TABLE `sys_file_record` (
  `file_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `file_name` varchar(255) NOT NULL COMMENT '存储文件名',
  `original_name` varchar(255) NOT NULL COMMENT '原始文件名',
  `file_path` varchar(500) NOT NULL COMMENT '文件存储路径',
  `file_url` varchar(500) DEFAULT NULL COMMENT '文件访问地址',
  `file_ext` varchar(50) DEFAULT NULL COMMENT '文件扩展名',
  `file_size` bigint(20) DEFAULT 0 COMMENT '文件大小',
  `content_type` varchar(100) DEFAULT NULL COMMENT '文件MIME类型',
  `biz_type` varchar(100) DEFAULT NULL COMMENT '业务类型',
  `upload_user_id` bigint(20) DEFAULT NULL COMMENT '上传人ID',
  `upload_user_name` varchar(100) DEFAULT NULL COMMENT '上传人姓名',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0存在 2删除）',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`file_id`),
  KEY `idx_file_biz_type` (`biz_type`),
  KEY `idx_file_upload_user` (`upload_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一附件文件记录表';

-- 3. 文件业务关联表
CREATE TABLE `sys_file_biz_link` (
  `link_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `file_id` bigint(20) NOT NULL COMMENT '文件ID',
  `biz_type` varchar(100) NOT NULL COMMENT '业务类型',
  `biz_id` bigint(20) NOT NULL COMMENT '业务对象ID',
  `biz_sub_type` varchar(100) DEFAULT NULL COMMENT '业务子类型',
  `sort_no` int DEFAULT 0 COMMENT '排序号',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`link_id`),
  KEY `idx_file_biz_link_file` (`file_id`),
  KEY `idx_file_biz_link_biz` (`biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件业务关联表';
