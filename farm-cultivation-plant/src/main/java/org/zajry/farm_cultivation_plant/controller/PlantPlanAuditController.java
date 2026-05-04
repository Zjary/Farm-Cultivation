package org.zajry.farm_cultivation_plant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_plant.domain.PlantPlanAudit;
import org.zajry.farm_cultivation_plant.service.IPlantPlanAuditService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/plan/audit")
public class PlantPlanAuditController {

    @Autowired
    private IPlantPlanAuditService plantPlanAuditService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(PlantPlanAudit query) {
        normalizePaging(query);
        List<PlantPlanAudit> rows = plantPlanAuditService.selectList(query);
        long total = plantPlanAuditService.countList(query);
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("total", total);
        data.put("pageNum", query.getPageNum());
        data.put("pageSize", query.getPageSize());
        return Result.success(data);
    }

    /** 仅数字 id，避免与路径片段 list 等歧义（虽通常由 Spring 先匹配固定 /list） */
    @GetMapping("/{auditId:\\d+}")
    public Result<PlantPlanAudit> getInfo(@PathVariable Long auditId) {
        return Result.success(plantPlanAuditService.selectById(auditId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody PlantPlanAudit row) {
        try {
            return Result.success(plantPlanAuditService.insert(row));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    private void normalizePaging(PlantPlanAudit query) {
        if (query.getPageNum() == null || query.getPageNum() < 1) {
            query.setPageNum(1);
        }
        if (query.getPageSize() == null || query.getPageSize() < 1) {
            query.setPageSize(10);
        }
    }
}
