package org.zajry.farm_cultivation_plant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_plant.domain.HarvestRecord;
import org.zajry.farm_cultivation_plant.service.IHarvestRecordService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/harvest")
public class HarvestRecordController {

    @Autowired
    private IHarvestRecordService harvestRecordService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(HarvestRecord query) {
        normalizePaging(query);
        List<HarvestRecord> rows = harvestRecordService.selectHarvestRecordList(query);
        long total = harvestRecordService.countHarvestRecordList(query);
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("total", total);
        data.put("pageNum", query.getPageNum());
        data.put("pageSize", query.getPageSize());
        return Result.success(data);
    }

    @GetMapping("/{harvestId:\\d+}")
    public Result<HarvestRecord> getInfo(@PathVariable Long harvestId) {
        return Result.success(harvestRecordService.selectHarvestRecordById(harvestId));
    }

    @GetMapping("/plan/{planId:\\d+}")
    public Result<List<HarvestRecord>> listByPlan(@PathVariable Long planId,
                                                  @RequestParam(value = "status", required = false) String status) {
        HarvestRecord query = new HarvestRecord();
        query.setPlanId(planId);
        query.setStatus(status);
        query.setPageNum(null);
        query.setPageSize(null);
        return Result.success(harvestRecordService.selectHarvestRecordList(query));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody HarvestRecord row) {
        try {
            return Result.success(harvestRecordService.insertHarvestRecord(row));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody HarvestRecord row) {
        try {
            return Result.success(harvestRecordService.updateHarvestRecord(row));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/finish/{harvestId:\\d+}")
    public Result<Integer> finish(@PathVariable Long harvestId) {
        try {
            return Result.success(harvestRecordService.finishHarvestRecord(harvestId));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{harvestId:\\d+}")
    public Result<Integer> remove(@PathVariable Long harvestId) {
        try {
            return Result.success(harvestRecordService.deleteHarvestRecordById(harvestId));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    private void normalizePaging(HarvestRecord query) {
        if (query.getPageNum() == null || query.getPageNum() < 1) {
            query.setPageNum(1);
        }
        if (query.getPageSize() == null || query.getPageSize() < 1) {
            query.setPageSize(10);
        }
    }
}
