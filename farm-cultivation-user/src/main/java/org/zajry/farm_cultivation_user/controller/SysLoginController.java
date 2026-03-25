package org.zajry.farm_cultivation_user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_user.domain.LoginBody;
import org.zajry.farm_cultivation_user.domain.SysUser;
import org.zajry.farm_cultivation_user.service.ISysLoginService;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录验证
 */
@RestController
public class SysLoginController {
    @Autowired
    private ISysLoginService loginService;

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginBody loginBody) {
        String token = loginService.login(loginBody);
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        return Result.success(map);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody SysUser user) {
        loginService.register(user);
        return Result.success("注册成功");
    }
    /**
     * 登出
     */
    @PostMapping("/logout")
    public Result<String> logout(@RequestBody SysUser user) {
        return Result.success("登出成功");
    }
}
