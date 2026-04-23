package org.zajry.farm_cultivation_user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_user.domain.SysUser;
import org.zajry.farm_cultivation_user.service.ISysUserService;
import org.zajry.farm_cultivation_common.annotation.RequiresPermissions;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.List;

/**
 * 用户信息Controller
 */
@RestController
@RequestMapping("/user")
public class SysUserController {
    @Autowired
    private ISysUserService userService;

    /**
     * 查询用户列表
     */
    @GetMapping("/list")
    @RequiresPermissions({"user:list"})
    public Result<List<SysUser>> list(SysUser user) {
        List<SysUser> list = userService.selectUserList(user);
        return Result.success(list);
    }


    /**
     * 获取用户详细信息
     */
    @GetMapping("/{userId}")
    @RequiresPermissions({"user:query"})
    public Result<SysUser> getInfo(@PathVariable("userId") Long userId) {
        return Result.success(userService.selectUserById(userId));
    }

    /**
     * 新增用户
     */
    @PostMapping
    @RequiresPermissions({"user:add"})
    public Result<Integer> add(@RequestBody SysUser user) {
        // 密码加密逻辑可在Service层实现，此处暂略
        return Result.success(userService.insertUser(user));
    }

    /**
     * 修改用户
     */
    @PutMapping
    @RequiresPermissions({"user:edit"})
    public Result<Integer> edit(@RequestBody SysUser user) {
        return Result.success(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{userIds}")
    @RequiresPermissions({"user:delete"})
    public Result<Integer> remove(@PathVariable Long[] userIds) {
        int rows = 0;
        for (Long userId : userIds) {
            rows += userService.deleteUserById(userId);
        }
        return Result.success(rows);
    }
}