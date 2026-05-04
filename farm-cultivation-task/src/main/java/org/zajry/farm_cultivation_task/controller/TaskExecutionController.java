package org.zajry.farm_cultivation_task.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_task.domain.TaskExecution;
import org.zajry.farm_cultivation_task.service.ITaskExecutionService;
import java.util.List;

/**
 * 任务执行反馈Controller
 */
@RestController
@RequestMapping("/execution")
public class TaskExecutionController {
    @Autowired
    private ITaskExecutionService taskExecutionService;

    @GetMapping("/list")
    public Result<List<TaskExecution>> list(TaskExecution taskExecution) {
        return Result.success(taskExecutionService.selectTaskExecutionList(taskExecution));
    }

    @GetMapping("/{executionId}")
    public Result<TaskExecution> getInfo(@PathVariable("executionId") Long executionId) {
        return Result.success(taskExecutionService.selectTaskExecutionById(executionId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody TaskExecution taskExecution) {
        return Result.success(taskExecutionService.insertTaskExecution(taskExecution));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody TaskExecution taskExecution) {
        return Result.success(taskExecutionService.updateTaskExecution(taskExecution));
    }

    @DeleteMapping("/{executionId}")
    public Result<Integer> remove(@PathVariable("executionId") Long executionId) {
        return Result.success(taskExecutionService.deleteTaskExecutionById(executionId));
    }
}
