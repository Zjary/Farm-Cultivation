package org.zajry.farm_cultivation_task.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import org.zajry.farm_cultivation_task.service.ITaskInfoService;
import java.util.List;

/**
 * 农事任务Controller
 */
@RestController
@RequestMapping("/info")
public class TaskInfoController {
    @Autowired
    private ITaskInfoService taskInfoService;

    @GetMapping("/list")
    public Result<List<TaskInfo>> list(TaskInfo taskInfo) {
        return Result.success(taskInfoService.selectTaskInfoList(taskInfo));
    }

    @GetMapping("/{taskId}")
    public Result<TaskInfo> getInfo(@PathVariable("taskId") Long taskId) {
        return Result.success(taskInfoService.selectTaskInfoById(taskId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody TaskInfo taskInfo) {
        return Result.success(taskInfoService.insertTaskInfo(taskInfo));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody TaskInfo taskInfo) {
        return Result.success(taskInfoService.updateTaskInfo(taskInfo));
    }

    @DeleteMapping("/{taskId}")
    public Result<Integer> remove(@PathVariable("taskId") Long taskId) {
        return Result.success(taskInfoService.deleteTaskInfoById(taskId));
    }
}
