package org.zajry.farm_cultivation_input.domain;

import lombok.Data;
import java.util.Date;

/**
 * 投入品目录对象 input_catalog
 */
@Data
public class InputCatalog {
    private Long catalogId;
    private String catalogName;
    private Long categoryId;
    private String spec;
    private String unit;
    private String manufacturer;
    private Integer shelfLife;
    private String safetyStandard;
    private String status;
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;

    // 分类名称（冗余字段用于展示）
    private String categoryName;
}
