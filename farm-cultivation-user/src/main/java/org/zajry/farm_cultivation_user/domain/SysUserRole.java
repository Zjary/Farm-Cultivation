package org.zajry.farm_cultivation_user.domain;

import lombok.Data;

/**
 * 用户和角色关联表
 */
@Data
public class SysUserRole {
    /** 用户ID */
    private Long userId;

    /** 角色ID */
    private Long roleId;
}
