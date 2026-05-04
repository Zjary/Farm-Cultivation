package org.zajry.farm_cultivation_plant.domain;

import lombok.Data;

import java.util.Date;

/**
 * 计划变更 plant_plan_change
 */
@Data
public class PlantPlanChange {
    private Long changeId;
    private Long planId;
    private String changeContent;
    private String changeReason;
    /** 0待审核 1已生效 2已驳回 */
    private String status;
    private String createBy;
    private Date createTime;
    private Integer pageNum;
    private Integer pageSize;
}
