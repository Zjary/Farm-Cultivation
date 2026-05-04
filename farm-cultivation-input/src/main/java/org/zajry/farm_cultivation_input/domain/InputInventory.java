package org.zajry.farm_cultivation_input.domain;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 投入品库存对�?input_inventory
 */
@Data
public class InputInventory {
    private Long inventoryId;
    private Long catalogId;
    private Long supplierId;
    private String batchNo;
    private BigDecimal quantity;
    private BigDecimal minStock; // 最低库存预警值
    private BigDecimal unitPrice;
    private Date expiryDate;
    private Date createTime;
    private Date updateTime;
    private Integer pageNum;
    private Integer pageSize;

    // 冗余字段用于展示
    private String catalogName;
    private String supplierName;
    private String unit;

    // 状态标志
    private Boolean isLowStock; // 是否低库存
    private Boolean isExpired;  // 是否已过期
}
