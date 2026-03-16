package org.zajry.farm_cultivation_user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_user.domain.SysUser;
import java.util.List;

/**
 * 用户�?Mapper 接口
 */
@Mapper
public interface SysUserMapper {
    /**
     * 根据用户名查询用户信息
     */
    SysUser selectUserByUserName(String username);

    /**
     * 通过用户ID查询用户
     */
    SysUser selectUserById(Long userId);

    /**
     * 查询用户列表
     */
    List<SysUser> selectUserList(SysUser user);

    /**
     * 新增用户信息
     */
    int insertUser(SysUser user);

    /**
     * 修改用户信息
     */
    int updateUser(SysUser user);

    /**
     * 删除用户信息
     */
    int deleteUserById(Long userId);
}
