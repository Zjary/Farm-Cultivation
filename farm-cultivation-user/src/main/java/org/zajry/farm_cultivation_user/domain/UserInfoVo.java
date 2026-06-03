package org.zajry.farm_cultivation_user.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 当前登录用户信息（含角色与菜单权限）
 */
@Data
public class UserInfoVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private SysUser user;
    private List<String> roles = new ArrayList<>();
    private List<String> permissions = new ArrayList<>();
    /** 侧边栏菜单树（目录+菜单，来自数据库） */
    private List<SysMenu> menus = new ArrayList<>();
}
