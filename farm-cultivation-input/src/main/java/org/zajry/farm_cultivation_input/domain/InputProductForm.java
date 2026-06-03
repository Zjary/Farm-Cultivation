package org.zajry.farm_cultivation_input.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 投入品一站式录入表单，聚合目录、供应商关联、首次入库信息
 */
@Data
public class InputProductForm implements Serializable {
    private static final long serialVersionUID = 1L;

    // ======== InputCatalog 字段 ========
    private Long catalogId;
    private String catalogName;
    private Long categoryId;
    private String spec;
    private String unit;
    private String manufacturer;
    private Integer shelfLife;
    private String safetyStandard;
    private String status;
    private String remark;

    // ======== catalog_supplier 关联 ========
    private List<Long> supplierIds;

    // ======== 首次入库（可选）========
    private String batchNo;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date expiryDate;
    private BigDecimal minStock;
}
