package org.zajry.farm_cultivation_common.domain.plant;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.zajry.farm_cultivation_common.domain.base.BaseCrop;
import org.zajry.farm_cultivation_common.domain.base.BasePlot;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 种植计划对象 plant_plan（与 farm_plant.sql 一致）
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
    private Long seedCropId;
    private BigDecimal expectedArea;
    private BigDecimal expectedYield;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;
    /** 0草稿 1审核中 2执行中 3已完成 4已驳回 5已归档 6已终止 */
    private String status;
    private String delFlag;
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    private String updateBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    private String remark;
    private Integer pageNum;
    private Integer pageSize;

    private BasePlot plot;
    private BaseCrop crop;
    private BaseCrop seedCrop;
}
