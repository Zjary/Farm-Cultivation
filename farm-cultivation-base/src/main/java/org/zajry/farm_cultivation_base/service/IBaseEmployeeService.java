package org.zajry.farm_cultivation_base.service;

import org.zajry.farm_cultivation_base.domain.BaseEmployee;

import java.util.List;

/**
 * 员工信息 业务层
 */
public interface IBaseEmployeeService {

    /**
     * 查询员工信息列表
     */
    List<BaseEmployee> selectBaseEmployeeList(BaseEmployee employee);
    long countBaseEmployeeList(BaseEmployee employee);

    /**
     * 根据员工ID查询员工信息
     */
    BaseEmployee selectBaseEmployeeById(Long employeeId);

    /**
     * 根据用户ID查询员工信息
     */
    BaseEmployee selectBaseEmployeeByUserId(Long userId);

    /**
     * 新增员工信息
     */
    int insertBaseEmployee(BaseEmployee employee);

    /**
     * 修改员工信息
     */
    int updateBaseEmployee(BaseEmployee employee);

    /**
     * 删除员工信息
     */
    int deleteBaseEmployeeById(Long employeeId);

    /**
     * 批量删除员工信息
     */
    int deleteBaseEmployeeByIds(Long[] employeeIds);
}