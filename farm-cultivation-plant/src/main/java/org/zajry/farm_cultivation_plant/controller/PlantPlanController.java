package org.zajry.farm_cultivation_plant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import org.zajry.farm_cultivation_plant.service.IPlantPlanService;

import java.util.List;
import java.util.Map;

/**
 * 种植计划 Controller（plant_plan）
 */
@RestController
@RequestMapping("/plan")
public class PlantPlanController {
    @Autowired
    private IPlantPlanService plantPlanService;

    @GetMapping("/list")
    public Result<List<PlantPlan>> list(PlantPlan plantPlan) {
        return Result.success(plantPlanService.selectPlantPlanList(plantPlan));
    }

    /** 仅匹配数字 id，避免与 /plan/change、/plan/audit 等路径混淆 */
    @GetMapping("/{planId:\\d+}")
    public Result<PlantPlan> getInfo(@PathVariable("planId") Long planId) {
        return Result.success(plantPlanService.selectPlantPlanById(planId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody PlantPlan plantPlan) {
        return Result.success(plantPlanService.insertPlantPlan(plantPlan));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody PlantPlan plantPlan) {
        return Result.success(plantPlanService.updatePlantPlan(plantPlan));
    }

    @DeleteMapping("/{planId:\\d+}")
    public Result<Integer> remove(@PathVariable Long planId) {
        return Result.success(plantPlanService.deletePlantPlanById(planId));
    }

    /**
     * 更新计划状态：提交审核(0→1)、执行中、已完成、终止等
     */
    @PutMapping("/changeStatus")
    public Result<Integer> changeStatus(@RequestBody Map<String, Object> body) {
        if (body == null || body.get("planId") == null || body.get("status") == null) {
            return Result.error("planId、status 不能为空");
        }
        Long planId = body.get("planId") instanceof Number ? ((Number) body.get("planId")).longValue() : Long.parseLong(body.get("planId").toString());
        String status = body.get("status").toString();
        return Result.success(plantPlanService.updatePlanStatus(planId, status));
    }
}
