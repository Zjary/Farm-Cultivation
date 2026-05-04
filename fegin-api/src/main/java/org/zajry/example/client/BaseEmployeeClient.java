package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.base.BaseEmployee;

import java.util.List;

@FeignClient(name = "farm-cultivation-base", contextId = "baseEmployeeClient", path = "/base")
public interface BaseEmployeeClient {

    @GetMapping("/employee/list")
    Result<List<BaseEmployee>> list(BaseEmployee employee);

    @GetMapping("/employee/{employeeId}")
    Result<BaseEmployee> getInfo(@PathVariable("employeeId") Long employeeId);

    @GetMapping("/employee/user/{userId}")
    Result<BaseEmployee> getByUserId(@PathVariable("userId") Long userId);

    @PostMapping("/employee/create")
    Result<BaseEmployee> create(@RequestBody BaseEmployee employee);

    @PutMapping("/employee")
    Result<Integer> update(@RequestBody BaseEmployee employee);

    @DeleteMapping("/employee/{employeeIds}")
    Result<Integer> remove(@PathVariable("employeeIds") Long[] employeeIds);
}
