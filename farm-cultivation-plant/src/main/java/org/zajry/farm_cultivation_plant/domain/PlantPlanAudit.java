package org.zajry.farm_cultivation_plant.domain;

import lombok.Data;

import java.util.Date;

/**
 * 计划审核 plant_plan_audit
 */
@Data
public class PlantPlanAudit {
    private Long auditId;
    private Long planId;
    private Long auditUserId;
    private String auditUserName;
    /** 1通过 2驳回 */
    private String auditStatus;
    private String auditOpinion;
    private Date auditTime;
    private Integer pageNum;
    private Integer pageSize;
}
