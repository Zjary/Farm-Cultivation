package org.zajry.farm_cultivation_user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_user.domain.SysMenu;
import org.zajry.farm_cultivation_user.domain.UserMenuAssignRequest;
import org.zajry.farm_cultivation_user.service.ISysMenuService;
import org.zajry.farm_cultivation_common.annotation.RequiresPermissions;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.List;

/**
 * 菜单权限 Controller。
 * <p>映射同时包含 {@code /menu} 与 {@code /user/menu}：网关完整路径为 {@code /user/menu/...} 时，
 * 若 Nacos 未配置 {@code server.servlet.context-path=/user}，DispatcherServlet 仍可按 {@code /user/menu/**} 命中；
 * 若已配置 context-path，则实际路径为 {@code /menu/**}，由第一段 {@code /menu} 命中。
 */
@RestController
@RequestMapping({"/menu", "/user/menu"})
public class SysMenuController {

    @Autowired
    private ISysMenuService menuService;

    /**
     * 查询菜单列表
     */
    @GetMapping("/list")
    @RequiresPermissions({"menu:list"})
    public Result<List<SysMenu>> list(SysMenu menu) {
        List<SysMenu> list = menuService.selectMenuList(menu);
        return Result.success(list);
    }

    /**
     * 用户已授权菜单 ID（其所有角色的菜单并集）
     */
    @GetMapping("/checkedByUser/{userId:\\d+}")
    @RequiresPermissions({"user:query"})
    public Result<List<Long>> checkedByUser(@PathVariable Long userId) {
        return Result.success(menuService.selectMenuIdsByUserId(userId));
    }

    /**
     * 将菜单权限同步到用户关联的各角色
     */
    @PutMapping("/assignUser")
    @RequiresPermissions({"user:edit"})
    public Result<Integer> assignUserMenus(@RequestBody UserMenuAssignRequest body) {
        if (body.getUserId() == null) {
            return Result.error("userId 不能为空");
        }
        Long[] arr = body.getMenuIds() == null ? new Long[0]
                : body.getMenuIds().toArray(new Long[0]);
        int rows = menuService.assignMenusToUser(body.getUserId(), arr);
        if (rows < 0) {
            return Result.error("该用户未分配角色，请先在人员编辑中选择角色");
        }
        return Result.success(rows);
    }

    /**
     * 获取菜单详细信息
     */
    @GetMapping("/{menuId:\\d+}")
    @RequiresPermissions({"menu:query"})
    public Result<SysMenu> getInfo(@PathVariable("menuId") Long menuId) {
        return Result.success(menuService.selectMenuById(menuId));
    }

    /**
     * 新增菜单
     */
    @PostMapping
    @RequiresPermissions({"menu:add"})
    public Result<Integer> add(@RequestBody SysMenu menu) {
        return Result.success(menuService.insertMenu(menu));
    }

    /**
     * 修改菜单
     */
    @PutMapping
    @RequiresPermissions({"menu:edit"})
    public Result<Integer> edit(@RequestBody SysMenu menu) {
        return Result.success(menuService.updateMenu(menu));
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{menuId:\\d+}")
    @RequiresPermissions({"menu:delete"})
    public Result<Integer> remove(@PathVariable Long menuId) {
        return Result.success(menuService.deleteMenuById(menuId));
    }

    /**
     * 获取菜单树列表
     */
    @GetMapping("/treeselect")
    public Result<List<SysMenu>> treeselect() {
        return Result.success(menuService.selectMenuTree());
    }

    /**
     * 根据角色ID查询菜单权限
     */
    @GetMapping("/roleMenuTreeselect/{roleId}")
    public Result<List<SysMenu>> roleMenuTreeselect(@PathVariable Long roleId) {
        return Result.success(menuService.selectMenuTreeByRoleId(roleId));
    }

    /**
     * 修改菜单状态
     */
    @PutMapping("/status")
    @RequiresPermissions({"menu:edit"})
    public Result<Integer> changeStatus(@RequestBody SysMenu menu) {
        return Result.success(menuService.updateMenu(menu));
    }
}