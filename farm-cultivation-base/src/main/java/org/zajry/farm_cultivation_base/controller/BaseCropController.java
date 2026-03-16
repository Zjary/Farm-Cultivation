package org.zajry.farm_cultivation_base.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.base.BaseCrop;
import org.zajry.farm_cultivation_base.service.IBaseCropService;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.List;

/**
 * 作物品种Controller
 */
@RestController
@RequestMapping("/crop")
public class BaseCropController {
    @Autowired
    private IBaseCropService baseCropService;

    /**
     * 查询作物品种列表
     */
    @GetMapping("/list")
    public Result<List<BaseCrop>> list(BaseCrop baseCrop) {
        List<BaseCrop> list = baseCropService.selectBaseCropList(baseCrop);
        return Result.success(list);
    }

    /**
     * 获取作物品种详细信息
     */
    @GetMapping("/{cropId}")
    public Result<BaseCrop> getInfo(@PathVariable("cropId") Long cropId) {
        return Result.success(baseCropService.selectBaseCropById(cropId));
    }

    /**
     * 新增作物品种
     */
    @PostMapping
    public Result<Integer> add(@Validated @RequestBody BaseCrop baseCrop) {
        return Result.success(baseCropService.insertBaseCrop(baseCrop));
    }

    /**
     * 修改作物品种
     */
    @PutMapping
    public Result<Integer> edit(@Validated @RequestBody BaseCrop baseCrop) {
        return Result.success(baseCropService.updateBaseCrop(baseCrop));
    }

    /**
     * 删除作物品种
     */
    @DeleteMapping("/{cropIds}")
    public Result<Integer> remove(@PathVariable Long[] cropIds) {
        int rows = 0;
        for (Long cropId : cropIds) {
            rows += baseCropService.deleteBaseCropById(cropId);
        }
        return Result.success(rows);
    }
}
