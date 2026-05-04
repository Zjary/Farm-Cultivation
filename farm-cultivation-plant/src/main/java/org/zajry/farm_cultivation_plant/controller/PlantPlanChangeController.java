package org.zajry.farm_cultivation_plant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_plant.domain.PlantPlanChange;
import org.zajry.farm_cultivation_plant.service.IPlantPlanChangeService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/plan/change")
public class PlantPlanChangeController {

    @Autowired
    private IPlantPlanChangeService plantPlanChangeService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(PlantPlanChange query) {
        normalizePaging(query);
        List<PlantPlanChange> rows = plantPlanChangeService.selectList(query);
        long total = plantPlanChangeService.countList(query);
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("total", total);
        data.put("pageNum", query.getPageNum());
        data.put("pageSize", query.getPageSize());
        return Result.success(data);
    }

    @GetMapping("/{changeId:\\d+}")
    public Result<PlantPlanChange> getInfo(@PathVariable Long changeId) {
        return Result.success(plantPlanChangeService.selectById(changeId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody PlantPlanChange row) {
        try {
            return Result.success(plantPlanChangeService.insert(row));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody PlantPlanChange row) {
        try {
            return Result.success(plantPlanChangeService.update(row));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    private void normalizePaging(PlantPlanChange query) {
        if (query.getPageNum() == null || query.getPageNum() < 1) {
            query.setPageNum(1);
        }
        if (query.getPageSize() == null || query.getPageSize() < 1) {
            query.setPageSize(10);
        }
    }
}
