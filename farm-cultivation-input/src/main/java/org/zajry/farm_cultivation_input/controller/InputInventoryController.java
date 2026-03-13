package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_input.domain.InputInventory;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import org.zajry.farm_cultivation_input.service.IInputInventoryService;
import java.util.List;

/**
 * 投入品库存Controller
 */
@RestController
@RequestMapping("/inventory")
public class InputInventoryController {
    @Autowired
    private IInputInventoryService inputInventoryService;

    @GetMapping("/list")
    public Result<List<InputInventory>> list(InputInventory inventory) {
        return Result.success(inputInventoryService.selectInventoryList(inventory));
    }

    @GetMapping("/{inventoryId}")
    public Result<InputInventory> getInfo(@PathVariable("inventoryId") Long inventoryId) {
        return Result.success(inputInventoryService.selectInventoryById(inventoryId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody InputInventory inventory) {
        return Result.success(inputInventoryService.insertInventory(inventory));
    }

    /**
     * 入库
     */
    @PostMapping("/stockIn")
    public Result<Integer> stockIn(@RequestBody InputStockRecord stockRecord) {
        return Result.success(inputInventoryService.stockIn(stockRecord));
    }

    /**
     * 出库
     */
    @PostMapping("/stockOut")
    public Result<Integer> stockOut(@RequestBody InputStockRecord stockRecord) {
        return Result.success(inputInventoryService.stockOut(stockRecord));
    }
}
