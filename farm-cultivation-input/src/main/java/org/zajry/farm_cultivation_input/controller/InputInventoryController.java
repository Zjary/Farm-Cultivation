package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_input.domain.InputInventory;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import org.zajry.farm_cultivation_input.service.IInputInventoryService;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 投入品库存Controller
 */
@RestController
@RequestMapping("/inventory")
public class InputInventoryController {
    @Autowired
    private IInputInventoryService inputInventoryService;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(InputInventory inventory) {
        normalizePaging(inventory);
        List<InputInventory> rows = inputInventoryService.selectInventoryList(inventory);
        long total = inputInventoryService.countInventoryList(inventory);
        Map<String, Object> data = new HashMap<>();
        data.put("rows", rows);
        data.put("total", total);
        data.put("pageNum", inventory.getPageNum());
        data.put("pageSize", inventory.getPageSize());
        return Result.success(data);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        List<InputInventory> list = inputInventoryService.selectInventoryList(new InputInventory());
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", list.size());
        stats.put("lowStock", list.stream().filter(this::isLowStock).count());
        stats.put("expired", list.stream().filter(item -> Boolean.TRUE.equals(item.getIsExpired())).count());
        stats.put("totalQuantity", list.stream()
                .map(InputInventory::getQuantity)
                .filter(quantity -> quantity != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return Result.success(stats);
    }

    @GetMapping("/{inventoryId}")
    public Result<InputInventory> getInfo(@PathVariable("inventoryId") Long inventoryId) {
        return Result.success(inputInventoryService.selectInventoryById(inventoryId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody InputInventory inventory) {
        return Result.success(inputInventoryService.insertInventory(inventory));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody InputInventory inventory) {
        return Result.success(inputInventoryService.updateInventory(inventory));
    }

    @DeleteMapping("/{inventoryId}")
    public Result<Integer> remove(@PathVariable("inventoryId") Long inventoryId) {
        return Result.success(inputInventoryService.deleteInventoryById(inventoryId));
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

    private boolean isLowStock(InputInventory inventory) {
        if (Boolean.TRUE.equals(inventory.getIsLowStock())) {
            return true;
        }
        if (inventory.getQuantity() == null || inventory.getMinStock() == null) {
            return false;
        }
        return inventory.getQuantity().compareTo(inventory.getMinStock()) <= 0;
    }

    private void normalizePaging(InputInventory inventory) {
        if (inventory.getPageNum() == null || inventory.getPageNum() < 1) {
            inventory.setPageNum(1);
        }
        if (inventory.getPageSize() == null || inventory.getPageSize() < 1) {
            inventory.setPageSize(10);
        }
    }
}
