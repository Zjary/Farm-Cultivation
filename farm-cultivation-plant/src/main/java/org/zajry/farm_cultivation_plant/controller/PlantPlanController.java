package org.zajry.farm_cultivation_plant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import org.zajry.farm_cultivation_plant.service.IPlantPlanService;
import java.util.List;

/**
 * 种植计划Controller
 */
@RestController
@RequestMapping("/plan")
public class PlantPlanController {
    @Autowired
    private IPlantPlanService plantPlanService;

    /**
     * 查询种植计划列表
     */
    @GetMapping("/list")
    public Result<List<PlantPlan>> list(PlantPlan plantPlan) {
        List<PlantPlan> list = plantPlanService.selectPlantPlanList(plantPlan);
        return Result.success(list);
    }

    /**
     * 获取种植计划详细信息
     */
    @GetMapping("/{planId}")
    public Result<PlantPlan> getInfo(@PathVariable("planId") Long planId) {
        return Result.success(plantPlanService.selectPlantPlanById(planId));
    }

    /**
     * 新增种植计划
     */
    @PostMapping
    public Result<Integer> add(@Validated @RequestBody PlantPlan plantPlan) {
        return Result.success(plantPlanService.insertPlantPlan(plantPlan));
    }

    /**
     * 修改种植计划
     */
    @PutMapping
    public Result<Integer> edit(@Validated @RequestBody PlantPlan plantPlan) {
        return Result.success(plantPlanService.updatePlantPlan(plantPlan));
    }

    /**
     * 删除种植计划
     */
    @DeleteMapping("/{planIds}")
    public Result<Integer> remove(@PathVariable Long[] planIds) {
        int rows = 0;
        for (Long planId : planIds) {
            rows += plantPlanService.deletePlantPlanById(planId);
        }
        return Result.success(rows);
    }
}
