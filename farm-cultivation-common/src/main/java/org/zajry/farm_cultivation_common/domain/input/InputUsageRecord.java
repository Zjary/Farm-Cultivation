package org.zajry.farm_cultivation_common.domain.input;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 投入品使用记录对�?input_usage_record
 */
@Data
public class InputUsageRecord {
    private Long usageId;
    private Long inventoryId;
    private Long plotId;
    private Long cropId;
    private Long planId;
    private Long taskId;
    private BigDecimal usageQuantity;
    private Date usageTime;
    private Long operatorId;
    private String operatorName;
    private Integer pageNum;
    private Integer pageSize;

    // 冗余字段用于展示
    private String catalogName;
    private String plotName;
    private String cropName;
    private String unit;
}
