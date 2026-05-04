package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.input.InputUsageRecord;
import org.zajry.farm_cultivation_input.service.IInputUsageRecordService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 投入品使用记录Controller
 */
@RestController
@RequestMapping("/usage")
public class InputUsageRecordController {
    @Autowired
    private IInputUsageRecordService inputUsageRecordService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(InputUsageRecord usageRecord) {
        normalizePaging(usageRecord);
        List<InputUsageRecord> rows = inputUsageRecordService.selectUsageRecordList(usageRecord);
        long total = inputUsageRecordService.countUsageRecordList(usageRecord);
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("total", total);
        data.put("pageNum", usageRecord.getPageNum());
        data.put("pageSize", usageRecord.getPageSize());
        return Result.success(data);
    }

    @GetMapping("/plan/{planId:\\d+}")
    public Result<List<InputUsageRecord>> listByPlan(@PathVariable("planId") Long planId) {
        InputUsageRecord query = new InputUsageRecord();
        query.setPlanId(planId);
        query.setPageNum(null);
        query.setPageSize(null);
        return Result.success(inputUsageRecordService.selectUsageRecordList(query));
    }

    @GetMapping("/{usageId}")
    public Result<InputUsageRecord> getInfo(@PathVariable("usageId") Long usageId) {
        return Result.success(inputUsageRecordService.selectUsageRecordById(usageId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody InputUsageRecord usageRecord) {
        return Result.success(inputUsageRecordService.insertUsageRecord(usageRecord));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody InputUsageRecord usageRecord) {
        return Result.success(inputUsageRecordService.updateUsageRecord(usageRecord));
    }

    @DeleteMapping("/{usageId}")
    public Result<Integer> remove(@PathVariable("usageId") Long usageId) {
        return Result.success(inputUsageRecordService.deleteUsageRecordById(usageId));
    }

    private void normalizePaging(InputUsageRecord usageRecord) {
        if (usageRecord.getPageNum() == null || usageRecord.getPageNum() < 1) {
            usageRecord.setPageNum(1);
        }
        if (usageRecord.getPageSize() == null || usageRecord.getPageSize() < 1) {
            usageRecord.setPageSize(10);
        }
    }
}
