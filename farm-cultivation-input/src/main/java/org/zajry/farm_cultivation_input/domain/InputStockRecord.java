package org.zajry.farm_cultivation_input.domain;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 库存流水记录对象 input_stock_record
 */
@Data
public class InputStockRecord {
    private Long recordId;
    private Long inventoryId;
    private String type; // 0入库 1出库
    private BigDecimal quantity;
    private Long operatorId;
    private String operatorName;
    private String purpose;
    private Long taskId;
    private Date createTime;
    private String remark;
    private Integer pageNum;
    private Integer pageSize;

    // 冗余字段用于展示
    private String catalogName;
    private String unit;
}
