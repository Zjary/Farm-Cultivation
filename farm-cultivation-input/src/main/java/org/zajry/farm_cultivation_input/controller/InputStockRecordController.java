package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import org.zajry.farm_cultivation_input.service.IInputInventoryService;
import org.zajry.farm_cultivation_input.service.IInputStockRecordService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 库存流水Controller
 */
@RestController
@RequestMapping("/stockRecord")
public class InputStockRecordController {
    @Autowired
    private IInputStockRecordService inputStockRecordService;

    @Autowired
    private IInputInventoryService inputInventoryService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(InputStockRecord stockRecord) {
        normalizePaging(stockRecord);
        List<InputStockRecord> rows = inputStockRecordService.selectStockRecordList(stockRecord);
        long total = inputStockRecordService.countStockRecordList(stockRecord);
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("total", total);
        data.put("pageNum", stockRecord.getPageNum());
        data.put("pageSize", stockRecord.getPageSize());
        return Result.success(data);
    }

    @GetMapping("/{recordId}")
    public Result<InputStockRecord> getInfo(@PathVariable("recordId") Long recordId) {
        return Result.success(inputStockRecordService.selectStockRecordById(recordId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody InputStockRecord stockRecord) {
        if (stockRecord == null || stockRecord.getType() == null || stockRecord.getType().trim().isEmpty()) {
            return Result.error("流水类型不能为空");
        }
        if ("1".equals(stockRecord.getType())) {
            return Result.success(inputInventoryService.stockOut(stockRecord));
        }
        if (!"0".equals(stockRecord.getType())) {
            return Result.error("流水类型仅支持入库或出库");
        }
        return Result.success(inputInventoryService.stockIn(stockRecord));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody InputStockRecord stockRecord) {
        return Result.success(inputStockRecordService.updateStockRecord(stockRecord));
    }

    @DeleteMapping("/{recordId}")
    public Result<Integer> remove(@PathVariable("recordId") Long recordId) {
        return Result.success(inputStockRecordService.deleteStockRecordById(recordId));
    }

    private void normalizePaging(InputStockRecord stockRecord) {
        if (stockRecord.getPageNum() == null || stockRecord.getPageNum() < 1) {
            stockRecord.setPageNum(1);
        }
        if (stockRecord.getPageSize() == null || stockRecord.getPageSize() < 1) {
            stockRecord.setPageSize(10);
        }
    }
}
