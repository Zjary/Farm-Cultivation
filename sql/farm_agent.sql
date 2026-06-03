-- =============================================
-- FarmCultivation AI Agent 数据库初始化脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS `farm_agent` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `farm_agent`;

-- ----------------------------
-- Table: agent_chat_session  对话会话表
-- ----------------------------
DROP TABLE IF EXISTS `agent_chat_session`;
CREATE TABLE `agent_chat_session` (
  `session_id`      bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `session_no`      varchar(50)  NOT NULL COMMENT '会话编号',
  `user_id`         bigint(20)   NOT NULL COMMENT '用户ID',
  `title`           varchar(200) DEFAULT NULL COMMENT '会话标题',
  `model_name`      varchar(50)  DEFAULT 'deepseek-chat' COMMENT '模型名称',
  `status`          char(1)      DEFAULT '0' COMMENT '状态（0进行中 1已归档）',
  `del_flag`        char(1)      DEFAULT '0' COMMENT '删除标志（0存在 2删除）',
  `create_by`       varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`     datetime     DEFAULT NULL COMMENT '创建时间',
  `update_by`       varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`     datetime     DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`session_id`),
  UNIQUE KEY `idx_session_no` (`session_no`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='AI Agent对话会话表';

-- ----------------------------
-- Table: agent_chat_message  对话消息表
-- ----------------------------
DROP TABLE IF EXISTS `agent_chat_message`;
CREATE TABLE `agent_chat_message` (
  `message_id`      bigint(20)   NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id`      bigint(20)   NOT NULL COMMENT '会话ID',
  `role`            varchar(20)  NOT NULL COMMENT '角色（user/assistant/tool）',
  `content`         text         NOT NULL COMMENT '消息内容',
  `tool_name`       varchar(100) DEFAULT NULL COMMENT '工具名称（role=tool时）',
  `tool_calls_json` text         DEFAULT NULL COMMENT '工具调用JSON（role=assistant含tool_calls时）',
  `token_count`     int(11)      DEFAULT 0 COMMENT 'Token消耗数',
  `create_time`     datetime     DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`message_id`),
  KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='AI Agent对话消息表';
