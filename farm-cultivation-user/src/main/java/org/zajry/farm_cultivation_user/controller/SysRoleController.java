package org.zajry.farm_cultivation_user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_user.domain.SysRole;
import org.zajry.farm_cultivation_user.service.ISysRoleService;
import org.zajry.farm_cultivation_common.annotation.RequiresPermissions;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.List;

/**
 * 角色信息Controller
 */
@RestController
@RequestMapping({"/role", "/user/role"})
public class SysRoleController {

    @Autowired
    private ISysRoleService roleService;

    /**
     * 查询角色列表
     */
    @GetMapping("/list")
    @RequiresPermissions({"role:list"})
    public Result<List<SysRole>> list(SysRole role) {
        List<SysRole> list = roleService.selectRoleList(role);
        return Result.success(list);
    }

    /**
     * 获取角色详细信息
     */
    @GetMapping("/{roleId}")
    @RequiresPermissions({"role:query"})
    public Result<SysRole> getInfo(@PathVariable("roleId") Long roleId) {
        return Result.success(roleService.selectRoleById(roleId));
    }

    /**
     * 新增角色
     */
    @PostMapping
    @RequiresPermissions({"role:add"})
    public Result<Integer> add(@RequestBody SysRole role) {
        return Result.success(roleService.insertRole(role));
    }

    /**
     * 修改角色
     */
    @PutMapping
    @RequiresPermissions({"role:edit"})
    public Result<Integer> edit(@RequestBody SysRole role) {
        return Result.success(roleService.updateRole(role));
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{roleIds}")
    @RequiresPermissions({"role:delete"})
    public Result<Integer> remove(@PathVariable Long[] roleIds) {
        return Result.success(roleService.deleteRoleByIds(roleIds));
    }

    /**
     * 修改角色状态
     */
    @PutMapping("/status")
    @RequiresPermissions({"role:edit"})
    public Result<Integer> changeStatus(@RequestBody SysRole role) {
        return Result.success(roleService.updateRole(role));
    }

    /**
     * 获取角色下拉树列表
     */
    @GetMapping("/optionSelect")
    public Result<List<SysRole>> optionSelect() {
        SysRole role = new SysRole();
        role.setStatus("0"); // 只返回正常状态的角色
        return Result.success(roleService.selectRoleList(role));
    }

    /**
     * 分配菜单权限
     */
    @PutMapping("/menu")
    @RequiresPermissions({"role:edit"})
    public Result<Integer> assignMenu(@RequestParam Long roleId, @RequestParam Long[] menuIds) {
        return Result.success(roleService.assignMenu(roleId, menuIds));
    }
}