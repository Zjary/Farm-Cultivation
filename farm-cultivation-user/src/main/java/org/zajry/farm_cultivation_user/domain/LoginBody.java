package org.zajry.farm_cultivation_user.domain;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录请求对象
 */
@Data
public class LoginBody implements Serializable {
    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;
}
