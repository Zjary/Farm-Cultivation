package org.zajry.farm_cultivation_user.domain;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 角色对象 sys_role
 */
@Data
public class SysRole implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long roleId;
    private String roleName;
    private String roleKey;
    private Integer roleSort;
    private String status;
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;
}
