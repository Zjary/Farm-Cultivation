package org.zajry.farm_cultivation_plant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import org.zajry.farm_cultivation_plant.service.IPlantPlanService;

import java.util.HashMap;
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
    public Result<Map<String, Object>> list(PlantPlan plantPlan) {
        normalizePaging(plantPlan);
        List<PlantPlan> rows = plantPlanService.selectPlantPlanList(plantPlan);
        long total = plantPlanService.countPlantPlanList(plantPlan);
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("total", total);
        data.put("pageNum", plantPlan.getPageNum());
        data.put("pageSize", plantPlan.getPageSize());
        return Result.success(data);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        List<PlantPlan> list = plantPlanService.selectPlantPlanList(new PlantPlan());
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", list.size());
        stats.put("draft", countByStatus(list, "0"));
        stats.put("auditing", countByStatus(list, "1"));
        stats.put("processing", countByStatus(list, "2"));
        stats.put("completed", countByStatus(list, "3"));
        stats.put("rejected", countByStatus(list, "4"));
        stats.put("archived", countByStatus(list, "5"));
        stats.put("terminated", countByStatus(list, "6"));
        return Result.success(stats);
    }

    /** 仅匹配数字 id，避免与 /plan/change、/plan/audit 等路径混淆 */
    @GetMapping("/{planId:\\d+}")
    public Result<PlantPlan> getInfo(@PathVariable("planId") Long planId) {
        return Result.success(plantPlanService.selectPlantPlanById(planId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody PlantPlan plantPlan) {
        try {
            return Result.success(plantPlanService.insertPlantPlan(plantPlan));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody PlantPlan plantPlan) {
        try {
            return Result.success(plantPlanService.updatePlantPlan(plantPlan));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{planId:\\d+}")
    public Result<Integer> remove(@PathVariable Long planId) {
        try {
            return Result.success(plantPlanService.deletePlantPlanById(planId));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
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
        try {
            return Result.success(plantPlanService.updatePlanStatus(planId, status));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    private long countByStatus(List<PlantPlan> list, String status) {
        return list.stream().filter(item -> status.equals(item.getStatus())).count();
    }

    private void normalizePaging(PlantPlan plantPlan) {
        if (plantPlan.getPageNum() == null || plantPlan.getPageNum() < 1) {
            plantPlan.setPageNum(1);
        }
        if (plantPlan.getPageSize() == null || plantPlan.getPageSize() < 1) {
            plantPlan.setPageSize(10);
        }
    }
}
