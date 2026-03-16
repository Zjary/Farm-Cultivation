package org.zajry.farm_cultivation_base.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.base.BasePlot;
import org.zajry.farm_cultivation_base.service.IBasePlotService;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.List;

/**
 * 地块信息Controller
 */
@RestController
@RequestMapping("/plot")
public class BasePlotController {
    @Autowired
    private IBasePlotService basePlotService;

    /**
     * 查询地块信息列表
     */
    @GetMapping("/list")
    public Result<List<BasePlot>> list(BasePlot basePlot) {
        List<BasePlot> list = basePlotService.selectBasePlotList(basePlot);
        return Result.success(list);
    }

    /**
     * 获取地块信息详细信息
     */
    @GetMapping("/{plotId}")
    public Result<BasePlot> getInfo(@PathVariable("plotId") Long plotId) {
        return Result.success(basePlotService.selectBasePlotById(plotId));
    }

    /**
     * 新增地块信息
     */
    @PostMapping
    public Result<Integer> add(@Validated @RequestBody BasePlot basePlot) {
        return Result.success(basePlotService.insertBasePlot(basePlot));
    }

    /**
     * 修改地块信息
     */
    @PutMapping
    public Result<Integer> edit(@Validated @RequestBody BasePlot basePlot) {
        return Result.success(basePlotService.updateBasePlot(basePlot));
    }

    /**
     * 删除地块信息
     */
    @DeleteMapping("/{plotIds}")
    public Result<Integer> remove(@PathVariable Long[] plotIds) {
        int rows = 0;
        for (Long plotId : plotIds) {
            rows += basePlotService.deleteBasePlotById(plotId);
        }
        return Result.success(rows);
    }
}
