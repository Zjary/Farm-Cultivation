package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import org.zajry.farm_cultivation_input.service.IInputStockRecordService;
import java.util.List;

/**
 * 库存流水Controller
 */
@RestController
@RequestMapping("/stockRecord")
public class InputStockRecordController {
    @Autowired
    private IInputStockRecordService inputStockRecordService;

    @GetMapping("/list")
    public Result<List<InputStockRecord>> list(InputStockRecord stockRecord) {
        return Result.success(inputStockRecordService.selectStockRecordList(stockRecord));
    }

    @GetMapping("/{recordId}")
    public Result<InputStockRecord> getInfo(@PathVariable("recordId") Long recordId) {
        return Result.success(inputStockRecordService.selectStockRecordById(recordId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody InputStockRecord stockRecord) {
        return Result.success(inputStockRecordService.insertStockRecord(stockRecord));
    }
}
