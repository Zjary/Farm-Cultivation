package org.zajry.farm_cultivation_base.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.zajry.farm_cultivation_base.domain.BaseEmployee;
import org.zajry.farm_cultivation_base.service.IBaseEmployeeService;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.List;

/**
 * 员工信息Controller
 */
@RestController
@RequestMapping("/employee")
public class BaseEmployeeController {

    @Autowired
    private IBaseEmployeeService baseEmployeeService;

    /**
     * 查询员工信息列表
     */
    @GetMapping("/list")
    public Result<List<BaseEmployee>> list(BaseEmployee employee) {
        List<BaseEmployee> list = baseEmployeeService.selectBaseEmployeeList(employee);
        return Result.success(list);
    }

    /**
     * 获取员工信息详细信息
     */
    @GetMapping("/{employeeId}")
    public Result<BaseEmployee> getInfo(@PathVariable("employeeId") Long employeeId) {
        return Result.success(baseEmployeeService.selectBaseEmployeeById(employeeId));
    }

    /**
     * 根据用户ID获取员工信息
     */
    @GetMapping("/user/{userId}")
    public Result<BaseEmployee> getByUserId(@PathVariable("userId") Long userId) {
        return Result.success(baseEmployeeService.selectBaseEmployeeByUserId(userId));
    }

    /**
     * 新增员工信息
     */
    @PostMapping
    public Result<Integer> add(@Validated @RequestBody BaseEmployee employee) {
        return Result.success(baseEmployeeService.insertBaseEmployee(employee));
    }

    /**
     * 修改员工信息
     */
    @PutMapping
    public Result<Integer> edit(@Validated @RequestBody BaseEmployee employee) {
        return Result.success(baseEmployeeService.updateBaseEmployee(employee));
    }

    /**
     * 删除员工信息
     */
    @DeleteMapping("/{employeeIds}")
    public Result<Integer> remove(@PathVariable Long[] employeeIds) {
        int rows = 0;
        for (Long employeeId : employeeIds) {
            rows += baseEmployeeService.deleteBaseEmployeeById(employeeId);
        }
        return Result.success(rows);
    }

    /**
     * 修改员工状态
     */
    @PutMapping("/status")
    public Result<Integer> changeStatus(@RequestBody BaseEmployee employee) {
        return Result.success(baseEmployeeService.updateBaseEmployee(employee));
    }
}