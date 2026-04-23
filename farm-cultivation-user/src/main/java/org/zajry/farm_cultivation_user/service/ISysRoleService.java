package org.zajry.farm_cultivation_user.service;

import org.zajry.farm_cultivation_user.domain.SysRole;
import java.util.List;

/**
 * 角色 业务层
 */
public interface ISysRoleService {

    /**
     * 查询角色列表
     */
    List<SysRole> selectRoleList(SysRole role);

    /**
     * 根据角色ID查询角色
     */
    SysRole selectRoleById(Long roleId);

    /**
     * 新增角色
     */
    int insertRole(SysRole role);

    /**
     * 修改角色
     */
    int updateRole(SysRole role);

    /**
     * 删除角色
     */
    int deleteRoleById(Long roleId);

    /**
     * 批量删除角色
     */
    int deleteRoleByIds(Long[] roleIds);

    /**
     * 分配菜单权限
     */
    int assignMenu(Long roleId, Long[] menuIds);
}