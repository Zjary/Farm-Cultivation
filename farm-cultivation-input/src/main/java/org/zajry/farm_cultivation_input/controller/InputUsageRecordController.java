package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.input.InputUsageRecord;
import org.zajry.farm_cultivation_input.service.IInputUsageRecordService;
import java.util.List;

/**
 * 投入品使用记录Controller
 */
@RestController
@RequestMapping("/usage")
public class InputUsageRecordController {
    @Autowired
    private IInputUsageRecordService inputUsageRecordService;

    @GetMapping("/list")
    public Result<List<InputUsageRecord>> list(InputUsageRecord usageRecord) {
        return Result.success(inputUsageRecordService.selectUsageRecordList(usageRecord));
    }

    @GetMapping("/{usageId}")
    public Result<InputUsageRecord> getInfo(@PathVariable("usageId") Long usageId) {
        return Result.success(inputUsageRecordService.selectUsageRecordById(usageId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody InputUsageRecord usageRecord) {
        return Result.success(inputUsageRecordService.insertUsageRecord(usageRecord));
    }
}
