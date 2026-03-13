package org.zajry.farm_cultivation_user.service;

import org.zajry.farm_cultivation_user.domain.LoginBody;
import org.zajry.farm_cultivation_user.domain.SysUser;

/**
 * 登录校验方法
 */
public interface ISysLoginService {
    /**
     * 登录验证
     */
    String login(LoginBody loginBody);

    /**
     * 注册
     */
    void register(SysUser user);
}
