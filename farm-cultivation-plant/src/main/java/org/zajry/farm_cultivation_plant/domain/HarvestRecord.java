package org.zajry.farm_cultivation_plant.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 采收记录 harvest_record
 */
@Data
public class HarvestRecord {
    private Long harvestId;
    private String harvestNo;
    private Long planId;
    private String planName;
    private Long plotId;
    private String plotName;
    private Long cropId;
    private String cropName;
    private Long seedCropId;
    private String seedCropName;
    private String seedBatchNo;
    private Date harvestDate;
    private Long harvesterId;
    private String harvesterName;
    private BigDecimal harvestQuantity;
    private String unit;
    private String batchNo;
    private String qualityStatus;
    /** 0草稿 1已完成 */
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
