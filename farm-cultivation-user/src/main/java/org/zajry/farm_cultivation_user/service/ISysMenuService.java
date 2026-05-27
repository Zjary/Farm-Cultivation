package org.zajry.farm_cultivation_user.service;

import org.zajry.farm_cultivation_user.domain.SysMenu;
import java.util.List;

/**
 * 菜单 业务层
 */
public interface ISysMenuService {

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
     * 获取菜单树结构
     */
    List<SysMenu> selectMenuTree();

    /**
     * 根据角色ID查询菜单权限
     */
    List<SysMenu> selectMenuTreeByRoleId(Long roleId);

    /**
     * 用户在所有关联角色下的菜单 ID 并集（用于「用户菜单权限」勾选回显）
     */
    List<Long> selectMenuIdsByUserId(Long userId);

    /**
     * 将菜单集合写入该用户下每一个关联角色（多角色时各角色菜单一致）
     */
    int assignMenusToUser(Long userId, Long[] menuIds);

    /**
     * 查询用户侧边栏菜单树（含祖先目录节点）
     */
    List<SysMenu> selectMenuTreeByUserId(Long userId);
}