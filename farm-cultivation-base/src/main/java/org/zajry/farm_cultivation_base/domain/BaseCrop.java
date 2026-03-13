package org.zajry.farm_cultivation_base.domain;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 作物品种对象 base_crop
 */
@Data
public class BaseCrop implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long cropId;
    private String cropName;
    private String variety;
    private Integer growthCycle;
    private String suitableCondition;
    private String technicalPoints;
    private String status;
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
}
