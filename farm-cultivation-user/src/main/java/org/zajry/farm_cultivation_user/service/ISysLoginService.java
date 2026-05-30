package org.zajry.farm_cultivation_user.service;

import org.zajry.farm_cultivation_user.domain.LoginBody;
import org.zajry.farm_cultivation_user.domain.SysUser;
import org.zajry.farm_cultivation_user.domain.UserInfoVo;

/**
 * 登录校验方法
 */
public interface ISysLoginService {
    /**
     * 登录验证
     */
    String login(LoginBody loginBody, String ip);

    /**
     * 注册
     */
    void register(SysUser user);

    /**
     * 根据 Token 获取当前用户信息（含角色与菜单权限）
     */
    UserInfoVo getUserInfo(String token);
}
