package org.zajry.farm_cultivation_user.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户与员工稳定映射。
 */
@Data
public class PersonLink implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private Long employeeId;
    private String linkStatus;
    private Date createTime;
    private Date updateTime;
}
