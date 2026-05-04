package org.zajry.farm_cultivation_user.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 为用户关联角色同步菜单权限（写入用户各角色在 sys_role_menu 中的菜单集合）
 */
@Data
public class UserMenuAssignRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private List<Long> menuIds;
}
