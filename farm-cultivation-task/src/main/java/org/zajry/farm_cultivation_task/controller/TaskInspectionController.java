package org.zajry.farm_cultivation_task.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_task.domain.TaskInspection;
import org.zajry.farm_cultivation_task.service.ITaskInspectionService;
import java.util.List;

/**
 * 任务验收记录Controller
 */
@RestController
@RequestMapping("/inspection")
public class TaskInspectionController {
    @Autowired
    private ITaskInspectionService taskInspectionService;

    @GetMapping("/list")
    public Result<List<TaskInspection>> list(TaskInspection taskInspection) {
        return Result.success(taskInspectionService.selectTaskInspectionList(taskInspection));
    }

    @GetMapping("/{inspectionId}")
    public Result<TaskInspection> getInfo(@PathVariable("inspectionId") Long inspectionId) {
        return Result.success(taskInspectionService.selectTaskInspectionById(inspectionId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody TaskInspection taskInspection) {
        return Result.success(taskInspectionService.insertTaskInspection(taskInspection));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody TaskInspection taskInspection) {
        return Result.success(taskInspectionService.updateTaskInspection(taskInspection));
    }

    @DeleteMapping("/{inspectionId}")
    public Result<Integer> remove(@PathVariable("inspectionId") Long inspectionId) {
        return Result.success(taskInspectionService.deleteTaskInspectionById(inspectionId));
    }
}
