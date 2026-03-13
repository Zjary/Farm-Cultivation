package org.zajry.farm_cultivation_plant.domain;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 种植计划对象 plant_plan
 */
@Data
public class PlantPlan implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long planId;
    private String planNo;
    private String planName;
    private Integer year;
    private String season;
    private Long plotId;
    private Long cropId;
    private BigDecimal expectedArea;
    private BigDecimal expectedYield;
    private Date startTime;
    private Date endTime;
    private String status;
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
}
