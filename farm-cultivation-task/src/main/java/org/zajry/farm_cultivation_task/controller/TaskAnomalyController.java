package org.zajry.farm_cultivation_task.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_task.domain.TaskAnomaly;
import org.zajry.farm_cultivation_task.service.ITaskAnomalyService;
import java.util.List;

/**
 * 异常上报记录Controller
 */
@RestController
@RequestMapping("/anomaly")
public class TaskAnomalyController {
    @Autowired
    private ITaskAnomalyService taskAnomalyService;

    @GetMapping("/list")
    public Result<List<TaskAnomaly>> list(TaskAnomaly taskAnomaly) {
        return Result.success(taskAnomalyService.selectTaskAnomalyList(taskAnomaly));
    }

    @GetMapping("/{anomalyId}")
    public Result<TaskAnomaly> getInfo(@PathVariable("anomalyId") Long anomalyId) {
        return Result.success(taskAnomalyService.selectTaskAnomalyById(anomalyId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody TaskAnomaly taskAnomaly) {
        return Result.success(taskAnomalyService.insertTaskAnomaly(taskAnomaly));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody TaskAnomaly taskAnomaly) {
        return Result.success(taskAnomalyService.updateTaskAnomaly(taskAnomaly));
    }

    @DeleteMapping("/{anomalyId}")
    public Result<Integer> remove(@PathVariable("anomalyId") Long anomalyId) {
        return Result.success(taskAnomalyService.deleteTaskAnomalyById(anomalyId));
    }
}
