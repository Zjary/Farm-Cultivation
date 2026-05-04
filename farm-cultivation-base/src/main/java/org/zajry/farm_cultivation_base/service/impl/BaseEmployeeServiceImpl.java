package org.zajry.farm_cultivation_base.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.zajry.farm_cultivation_base.domain.BaseEmployee;
import org.zajry.farm_cultivation_base.mapper.BaseEmployeeMapper;
import org.zajry.farm_cultivation_base.service.IBaseEmployeeService;
import java.util.List;

/**
 * 员工信息 业务层实现
 */
@Service
public class BaseEmployeeServiceImpl implements IBaseEmployeeService {

    @Autowired
    private BaseEmployeeMapper baseEmployeeMapper;

    @Override
    public List<BaseEmployee> selectBaseEmployeeList(BaseEmployee employee) {
        return baseEmployeeMapper.selectBaseEmployeeList(employee);
    }

    @Override
    public long countBaseEmployeeList(BaseEmployee employee) {
        return baseEmployeeMapper.countBaseEmployeeList(employee);
    }

    @Override
    public BaseEmployee selectBaseEmployeeById(Long employeeId) {
        return baseEmployeeMapper.selectBaseEmployeeById(employeeId);
    }

    @Override
    public BaseEmployee selectBaseEmployeeByUserId(Long userId) {
        return baseEmployeeMapper.selectBaseEmployeeByUserId(userId);
    }

    @Override
    @Transactional
    public int insertBaseEmployee(BaseEmployee employee) {
        return baseEmployeeMapper.insertBaseEmployee(employee);
    }

    @Override
    @Transactional
    public int updateBaseEmployee(BaseEmployee employee) {
        return baseEmployeeMapper.updateBaseEmployee(employee);
    }

    @Override
    @Transactional
    public int deleteBaseEmployeeById(Long employeeId) {
        return baseEmployeeMapper.deleteBaseEmployeeById(employeeId);
    }

    @Override
    @Transactional
    public int deleteBaseEmployeeByIds(Long[] employeeIds) {
        int rows = 0;
        for (Long employeeId : employeeIds) {
            rows += baseEmployeeMapper.deleteBaseEmployeeById(employeeId);
        }
        return rows;
    }
}