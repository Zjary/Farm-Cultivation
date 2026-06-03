-- =============================================
-- 投入品模块优化迁移脚本
-- 1. 新增 catalog_supplier 中间表（目录-供应商多对多）
-- 2. input_inventory 表补充 min_stock 字段
-- =============================================

USE `farm_input`;

-- 1. 投入品目录供应商关联表
DROP TABLE IF EXISTS `catalog_supplier`;
CREATE TABLE `catalog_supplier` (
    `catalog_id` bigint(20) NOT NULL COMMENT '目录ID',
    `supplier_id` bigint(20) NOT NULL COMMENT '供应商ID',
    PRIMARY KEY (`catalog_id`, `supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投入品目录供应商关联表';

-- 2. 库存表补充最低库存预警值字段（幂等：仅不存在时添加）
-- 该字段在 Java 域对象 InputInventory.java 中已存在，但建表 SQL 遗漏
SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
     WHERE TABLE_SCHEMA = 'farm_input'
       AND TABLE_NAME = 'input_inventory'
       AND COLUMN_NAME = 'min_stock') = 0,
    'ALTER TABLE `input_inventory` ADD COLUMN `min_stock` decimal(12,2) DEFAULT NULL COMMENT ''最低库存预警值'' AFTER `quantity`;',
    'SELECT ''min_stock column already exists, skipping.'' AS msg;'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
