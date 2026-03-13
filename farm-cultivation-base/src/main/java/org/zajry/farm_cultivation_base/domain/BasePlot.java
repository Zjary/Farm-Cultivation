package org.zajry.farm_cultivation_base.domain;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 地块信息对象 base_plot
 */
@Data
public class BasePlot implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long plotId;
    private String plotNo;
    private String location;
    private BigDecimal area;
    private String soilType;
    private String fertilityLevel;
    private String status;
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
}
