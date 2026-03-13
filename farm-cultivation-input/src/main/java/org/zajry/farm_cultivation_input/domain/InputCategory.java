package org.zajry.farm_cultivation_input.domain;

import lombok.Data;
import java.util.Date;

/**
 * 投入品分类对象 input_category
 */
@Data
public class InputCategory {
    private Long categoryId;
    private String categoryName;
    private Long parentId;
    private Integer orderNum;
    private String status;
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
}
