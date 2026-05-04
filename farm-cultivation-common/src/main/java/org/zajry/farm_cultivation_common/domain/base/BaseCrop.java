package org.zajry.farm_cultivation_common.domain.base;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 作物品种对象 base_crop
 */
@Data
public class BaseCrop implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long cropId;
    @NotBlank(message = "作物名称不能为空")
    private String cropName;
    @NotBlank(message = "作物品种不能为空")
    private String variety;
    private Integer growthCycle;
    /** 0普通作物 1种子/种苗 */
    private String cropType;
    private String seedBatchNo;
    private String supplierName;
    private String sourceType;
    private Date purchaseDate;
    private BigDecimal purchaseQuantity;
    private String unit;
    private String certificateNo;
    private String quarantineNo;
    private String suitableCondition;
    private String technicalPoints;
    private String status;
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
    private Integer pageNum;
    private Integer pageSize;
}
