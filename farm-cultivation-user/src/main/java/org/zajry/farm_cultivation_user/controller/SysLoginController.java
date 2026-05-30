package org.zajry.farm_cultivation_user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.utils.JwtUtils;
import org.zajry.farm_cultivation_user.domain.LoginBody;
import org.zajry.farm_cultivation_user.domain.SysUser;
import org.zajry.farm_cultivation_user.domain.UserInfoVo;
import org.zajry.farm_cultivation_user.service.ISysLoginService;

import javax.servlet.http.HttpServletRequest;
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
    public Result<Map<String, Object>> login(@RequestBody LoginBody loginBody, HttpServletRequest request) {
        String ip = getClientIp(request);
        String token = loginService.login(loginBody, ip);
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("userId", JwtUtils.getUserIdFromToken(token));
        return Result.success(map);
    }

    /**
     * 获取当前登录用户信息（含角色与菜单权限）
     */
    @GetMapping("/info")
    public Result<UserInfoVo> getInfo(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return Result.success(loginService.getUserInfo(authorization));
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

    /**
     * 获取客户端真实IP，优先从代理头获取
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理时取第一个非unknown的IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
