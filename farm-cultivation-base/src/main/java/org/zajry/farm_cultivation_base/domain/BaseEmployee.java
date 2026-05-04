package org.zajry.farm_cultivation_base.domain;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 员工信息对象 base_employee
 */
@Data
public class BaseEmployee implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long employeeId;
    private Long userId;
    private String employeeName;
    private String gender;
    private Date entryDate;
    private String department;
    private String position;
    private String status;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private Integer pageNum;
    private Integer pageSize;
}