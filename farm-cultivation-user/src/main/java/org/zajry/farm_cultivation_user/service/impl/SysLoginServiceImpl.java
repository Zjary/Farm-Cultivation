package org.zajry.farm_cultivation_user.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.farm_cultivation_user.domain.LoginBody;
import org.zajry.farm_cultivation_user.domain.SysUser;
import org.zajry.farm_cultivation_user.domain.SysUserRole;
import org.zajry.farm_cultivation_user.mapper.SysUserMapper;
import org.zajry.farm_cultivation_user.mapper.SysUserRoleMapper;
import org.zajry.farm_cultivation_user.service.ISysLoginService;

import java.util.ArrayList;
import java.util.List;

/**
 * 登录校验业务层处理
 */
@Service
public class SysLoginServiceImpl implements ISysLoginService {
    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public String login(LoginBody loginBody) {
        // 简单模拟登录校验
        SysUser user = userMapper.selectUserByUserName(loginBody.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(loginBody.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 这里可以集成 JWT 或其他安全框架生成 token
        return "mock_token_" + user.getUserId();
    }

    @Override
    @Transactional
    public void register(SysUser user) {
        // 校验用户名是否存在
            if (userMapper.selectUserByUserName(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 设置默认属性
        user.setPassword("123456"); // 密码默认设为 123456
        user.setStatus("0");
        user.setDelFlag("0");
        
        // 保存用户信息
        userMapper.insertUser(user);
        
        // 默认分配普通用户角色(ID 假设为 2，见 SQL 初始数据)
        List<SysUserRole> userRoles = new ArrayList<>();
        SysUserRole ur = new SysUserRole();
        ur.setUserId(user.getUserId());
        ur.setRoleId(2L); // 农场主角色作为默认普通用户角色
        userRoles.add(ur);
        userRoleMapper.batchUserRole(userRoles);
    }
}
