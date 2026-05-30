package org.zajry.farm_cultivation_user.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.zajry.farm_cultivation_common.utils.JwtUtils;
import org.zajry.farm_cultivation_user.domain.LoginBody;
import org.zajry.farm_cultivation_user.domain.SysRole;
import org.zajry.farm_cultivation_user.domain.SysUser;
import org.zajry.farm_cultivation_user.domain.SysUserRole;
import org.zajry.farm_cultivation_user.domain.UserInfoVo;
import org.zajry.farm_cultivation_user.mapper.SysMenuMapper;
import org.zajry.farm_cultivation_user.mapper.SysRoleMapper;
import org.zajry.farm_cultivation_user.mapper.SysUserMapper;
import org.zajry.farm_cultivation_user.mapper.SysUserRoleMapper;
import org.zajry.farm_cultivation_user.service.ISysLoginService;
import org.zajry.farm_cultivation_user.service.ISysMenuService;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 登录校验业务层处理
 */
@Service
public class SysLoginServiceImpl implements ISysLoginService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysMenuMapper menuMapper;

    @Autowired
    private ISysMenuService menuService;

    @Override
    @Transactional
    public String login(LoginBody loginBody, String ip) {
        SysUser user = userMapper.selectUserByUserName(loginBody.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(loginBody.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 更新最近登录时间和登录IP
        user.setLoginDate(new java.util.Date());
        user.setLoginIp(ip);
        userMapper.updateUser(user);
        return JwtUtils.createToken(user.getUserId(), user.getUsername());
    }

    @Override
    @Transactional
    public void register(SysUser user) {
        if (!StringUtils.hasText(user.getUsername())) {
            throw new RuntimeException("用户名不能为空");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            throw new RuntimeException("密码不能为空");
        }
        if (userMapper.selectUserByUserName(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus("0");
        user.setDelFlag("0");

        userMapper.insertUser(user);

        List<SysUserRole> userRoles = new ArrayList<>();
        SysUserRole ur = new SysUserRole();
        ur.setUserId(user.getUserId());
        ur.setRoleId(2L);
        userRoles.add(ur);
        userRoleMapper.batchUserRole(userRoles);
    }

    @Override
    public UserInfoVo getUserInfo(String token) {
        Long userId = parseUserIdFromToken(token);
        if (userId == null) {
            throw new RuntimeException("登录状态无效，请重新登录");
        }
        SysUser user = userMapper.selectUserById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(null);

        List<SysRole> roleList = roleMapper.selectRolesByUserId(userId);
        List<String> roleKeys = new ArrayList<>();
        if (roleList != null) {
            for (SysRole role : roleList) {
                if (role != null && StringUtils.hasText(role.getRoleKey())) {
                    roleKeys.add(role.getRoleKey());
                }
            }
        }

        Set<String> permissionSet = new LinkedHashSet<>();
        List<String> dbPerms = menuMapper.selectPermsByUserId(userId);
        if (dbPerms != null) {
            permissionSet.addAll(dbPerms);
        }
        if (roleKeys.contains("admin")) {
            permissionSet.add("*:*:*");
        }

        UserInfoVo info = new UserInfoVo();
        info.setUser(user);
        info.setRoles(roleKeys);
        info.setPermissions(new ArrayList<>(permissionSet));
        info.setMenus(menuService.selectMenuTreeByUserId(userId));
        return info;
    }

    private Long parseUserIdFromToken(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        String raw = token.trim();
        if (raw.startsWith("Bearer ")) {
            raw = raw.substring(7).trim();
        }
        if (!JwtUtils.validateToken(raw)) {
            return null;
        }
        return JwtUtils.getUserIdFromToken(raw);
    }
}
