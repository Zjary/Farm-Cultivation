package org.zajry.farm_cultivation_user.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户与角色关联表 Mapper 接口
 */
@Mapper
public interface SysUserRoleMapper {
    /**
     * 批量新增用户角色信息
     */
    int batchUserRole(List<org.zajry.farm_cultivation_user.domain.SysUserRole> userRoleList);

    /**
     * 通过用户ID删除用户和角色关联信息
     */
    int deleteUserRoleByUserId(Long userId);

    /**
     * 查询用户关联的角色 ID 列表
     */
    java.util.List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
}
