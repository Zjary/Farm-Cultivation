package org.zajry.farm_cultivation_user.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.farm_cultivation_user.domain.SysMenu;

import org.zajry.farm_cultivation_user.mapper.SysMenuMapper;
import org.zajry.farm_cultivation_user.mapper.SysRoleMenuMapper;
import org.zajry.farm_cultivation_user.mapper.SysUserRoleMapper;
import org.zajry.farm_cultivation_user.service.ISysMenuService;
import org.zajry.farm_cultivation_user.service.ISysRoleService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 菜单 业务层实现
 */
@Service
public class SysMenuServiceImpl implements ISysMenuService {

    @Autowired
    private SysMenuMapper menuMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Autowired
    private ISysRoleService roleService;

    @Override
    public List<SysMenu> selectMenuList(SysMenu menu) {
        return menuMapper.selectMenuList(menu);
    }

    @Override
    public SysMenu selectMenuById(Long menuId) {
        return menuMapper.selectMenuById(menuId);
    }

    @Override
    @Transactional
    public int insertMenu(SysMenu menu) {
        return menuMapper.insertMenu(menu);
    }

    @Override
    @Transactional
    public int updateMenu(SysMenu menu) {
        return menuMapper.updateMenu(menu);
    }

    @Override
    @Transactional
    public int deleteMenuById(Long menuId) {
        return menuMapper.deleteMenuById(menuId);
    }

    @Override
    public List<SysMenu> selectMenuTree() {
        return buildMenuTree(menuMapper.selectMenuTree());
    }

    @Override
    public List<SysMenu> selectMenuTreeByRoleId(Long roleId) {
        return buildMenuTree(menuMapper.selectMenuTreeByRoleId(roleId));
    }

    /**
     * 将 Mapper 返回的扁平行列表组装为 parentId 树；children 由代码填充，避免 MyBatis 自引用 resultMap 与 JSON 无限递归。
     */
    private static List<SysMenu> buildMenuTree(List<SysMenu> flat) {
        if (flat == null || flat.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, SysMenu> byId = new LinkedHashMap<>();
        for (SysMenu m : flat) {
            if (m.getMenuId() != null && !byId.containsKey(m.getMenuId())) {
                byId.put(m.getMenuId(), m);
            }
        }
        for (SysMenu m : byId.values()) {
            m.setChildren(new ArrayList<>());
        }
        List<SysMenu> roots = new ArrayList<>();
        for (SysMenu m : byId.values()) {
            Long pid = m.getParentId();
            if (pid == null || pid == 0L) {
                roots.add(m);
            } else {
                SysMenu parent = byId.get(pid);
                if (parent != null) {
                    parent.getChildren().add(m);
                } else {
                    roots.add(m);
                }
            }
        }
        sortMenuTree(roots);
        return roots;
    }

    private static void sortMenuTree(List<SysMenu> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        nodes.sort(Comparator.comparing(SysMenu::getOrderNum, Comparator.nullsLast(Comparator.naturalOrder())));
        for (SysMenu n : nodes) {
            sortMenuTree(n.getChildren());
        }
    }

    @Override
    public List<Long> selectMenuIdsByUserId(Long userId) {
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (Long roleId : roleIds) {
            List<Long> mids = roleMenuMapper.selectMenuIdsByRoleId(roleId);
            if (mids != null) {
                ids.addAll(mids);
            }
        }
        return new ArrayList<>(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int assignMenusToUser(Long userId, Long[] menuIds) {
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return -1;
        }
        int n = 0;
        for (Long roleId : roleIds) {
            n += roleService.assignMenu(roleId, menuIds);
        }
        return n;
    }
}