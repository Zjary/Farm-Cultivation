package org.zajry.farm_cultivation_input.domain;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 投入品库存对象 input_inventory
 */
@Data
public class InputInventory {
    private Long inventoryId;
    private Long catalogId;
    private Long supplierId;
    private String batchNo;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private Date expiryDate;
    private Date createTime;
    private Date updateTime;

    // 冗余字段用于展示
    private String catalogName;
    private String supplierName;
}
