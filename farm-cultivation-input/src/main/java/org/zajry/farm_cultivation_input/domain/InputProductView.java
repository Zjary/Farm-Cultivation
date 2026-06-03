package org.zajry.farm_cultivation_input.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 投入品详情视图，聚合目录、供应商列表、最近库存
 */
@Data
public class InputProductView implements Serializable {
    private static final long serialVersionUID = 1L;

    // ======== InputCatalog 字段 ========
    private Long catalogId;
    private String catalogName;
    private Long categoryId;
    private String categoryName;
    private String spec;
    private String unit;
    private String manufacturer;
    private Integer shelfLife;
    private String safetyStandard;
    private String status;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;

    // ======== 关联供应商列表 ========
    private List<InputSupplier> suppliers;

    // ======== 最近库存记录 ========
    private List<InputInventory> inventories;
}
