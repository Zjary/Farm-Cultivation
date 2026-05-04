package org.zajry.farm_cultivation_user.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联 数据层
 */
public interface SysRoleMenuMapper {

    /**
     * 根据角色ID删除角色菜单关联
     */
    int deleteRoleMenuByRoleId(Long roleId);

    /**
     * 批量删除角色菜单关联
     */
    int deleteRoleMenuByRoleIds(Long[] roleIds);

    /**
     * 批量新增角色菜单关联
     */
    int batchRoleMenu(@Param("roleId") Long roleId, @Param("menuIds") Long[] menuIds);

    /**
     * 根据角色ID查询菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(Long roleId);
}