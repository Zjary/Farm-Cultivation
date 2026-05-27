package org.zajry.farm_cultivation_user.mapper;

import org.zajry.farm_cultivation_user.domain.SysMenu;
import java.util.List;

/**
 * 菜单 数据层
 */
public interface SysMenuMapper {

    /**
     * 查询菜单列表
     */
    List<SysMenu> selectMenuList(SysMenu menu);

    /**
     * 根据菜单ID查询菜单
     */
    SysMenu selectMenuById(Long menuId);

    /**
     * 新增菜单
     */
    int insertMenu(SysMenu menu);

    /**
     * 修改菜单
     */
    int updateMenu(SysMenu menu);

    /**
     * 删除菜单
     */
    int deleteMenuById(Long menuId);

    /**
     * 查询菜单树结构
     */
    List<SysMenu> selectMenuTree();

    /**
     * 根据角色ID查询菜单权限
     */
    List<SysMenu> selectMenuTreeByRoleId(Long roleId);

    /**
     * 查询用户拥有的菜单权限标识（去重）
     */
    List<String> selectPermsByUserId(Long userId);
}