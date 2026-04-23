package org.zajry.farm_cultivation_user.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.farm_cultivation_user.domain.SysRole;

import org.zajry.farm_cultivation_user.mapper.SysRoleMapper;
import org.zajry.farm_cultivation_user.mapper.SysRoleMenuMapper;
import org.zajry.farm_cultivation_user.service.ISysRoleService;
import java.util.ArrayList;
import java.util.List;

/**
 * 角色 业务层实现
 */
@Service
public class SysRoleServiceImpl implements ISysRoleService {

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<SysRole> selectRoleList(SysRole role) {
        return roleMapper.selectRoleList(role);
    }

    @Override
    public SysRole selectRoleById(Long roleId) {
        return roleMapper.selectRoleById(roleId);
    }

    @Override
    @Transactional
    public int insertRole(SysRole role) {
        return roleMapper.insertRole(role);
    }

    @Override
    @Transactional
    public int updateRole(SysRole role) {
        return roleMapper.updateRole(role);
    }

    @Override
    @Transactional
    public int deleteRoleById(Long roleId) {
        // 删除角色菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }

    @Override
    @Transactional
    public int deleteRoleByIds(Long[] roleIds) {
        // 批量删除角色菜单关联
        roleMenuMapper.deleteRoleMenuByRoleIds(roleIds);
        return roleMapper.deleteRoleByIds(roleIds);
    }

    @Override
    @Transactional
    public int assignMenu(Long roleId, Long[] menuIds) {
        // 1. 删除原有的角色菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        
        // 2. 添加新的角色菜单关联
        if (menuIds != null && menuIds.length > 0) {
            List<Long[]> roleMenuList = new ArrayList<>();
            for (Long menuId : menuIds) {
                Long[] roleMenu = new Long[2];
                roleMenu[0] = roleId;
                roleMenu[1] = menuId;
                roleMenuList.add(roleMenu);
            }
            return roleMenuMapper.batchRoleMenu(roleMenuList);
        }
        return 0;
    }
}