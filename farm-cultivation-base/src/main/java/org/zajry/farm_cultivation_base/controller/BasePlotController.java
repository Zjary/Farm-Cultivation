package org.zajry.farm_cultivation_base.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.base.BasePlot;
import org.zajry.farm_cultivation_base.service.IBasePlotService;
import org.zajry.farm_cultivation_common.domain.Result;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 地块信息Controller
 */
@RestController
@RequestMapping("/plot")
public class BasePlotController {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private IBasePlotService basePlotService;

    /**
     * 查询地块信息列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(BasePlot basePlot) {
        normalizePaging(basePlot);
        List<BasePlot> list = basePlotService.selectBasePlotList(basePlot);
        long total = basePlotService.countBasePlotList(basePlot);
        Map<String, Object> data = new HashMap<>();
        data.put("rows", list);
        data.put("total", total);
        data.put("pageNum", basePlot.getPageNum());
        data.put("pageSize", basePlot.getPageSize());
        return Result.success(data);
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
        Result<Integer> validation = validatePlotGeometry(basePlot);
        if (validation != null) {
            return validation;
        }
        return Result.success(basePlotService.insertBasePlot(basePlot));
    }

    /**
     * 修改地块信息
     */
    @PutMapping
    public Result<Integer> edit(@Validated @RequestBody BasePlot basePlot) {
        Result<Integer> validation = validatePlotGeometry(basePlot);
        if (validation != null) {
            return validation;
        }
        return Result.success(basePlotService.updateBasePlot(basePlot));
    }

    /**
     * 更新地块状态（0空闲 1种植中 2休耕）
     */
    @PutMapping("/status")
    public Result<Integer> updateStatus(@RequestBody BasePlot basePlot) {
        if (basePlot.getPlotId() == null) {
            return Result.error("地块ID不能为空");
        }
        if (basePlot.getStatus() == null || basePlot.getStatus().isBlank()) {
            return Result.error("地块状态不能为空");
        }
        return Result.success(basePlotService.updatePlotStatus(basePlot.getPlotId(), basePlot.getStatus()));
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

    private void normalizePaging(BasePlot basePlot) {
        if (basePlot.getPageNum() == null || basePlot.getPageNum() < 1) {
            basePlot.setPageNum(1);
        }
        if (basePlot.getPageSize() == null || basePlot.getPageSize() < 1) {
            basePlot.setPageSize(10);
        }
    }

    private Result<Integer> validatePlotGeometry(BasePlot basePlot) {
        if (basePlot.getCenterLng() == null || basePlot.getCenterLat() == null) {
            return Result.error("请先在地图中确定地块中心坐标");
        }
        if (isOutOfRange(basePlot.getCenterLng(), new BigDecimal("-180"), new BigDecimal("180"))) {
            return Result.error("地块中心经度超出有效范围");
        }
        if (isOutOfRange(basePlot.getCenterLat(), new BigDecimal("-90"), new BigDecimal("90"))) {
            return Result.error("地块中心纬度超出有效范围");
        }
        try {
            List<Map<String, Object>> points = OBJECT_MAPPER.readValue(
                    basePlot.getBoundaryPoints(),
                    new TypeReference<List<Map<String, Object>>>() {}
            );
            if (points == null || points.size() < 3) {
                return Result.error("地块边界至少需要 3 个点");
            }
        } catch (Exception e) {
            return Result.error("地块边界数据格式不正确");
        }

        if (basePlot.getGeoJson() == null || basePlot.getGeoJson().trim().isEmpty()) {
            return Result.error("地块 GeoJSON 不能为空");
        }
        return null;
    }

    private boolean isOutOfRange(BigDecimal value, BigDecimal min, BigDecimal max) {
        return value.compareTo(min) < 0 || value.compareTo(max) > 0;
    }
}
