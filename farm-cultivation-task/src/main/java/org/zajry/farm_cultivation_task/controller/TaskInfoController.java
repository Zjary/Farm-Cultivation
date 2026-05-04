package org.zajry.farm_cultivation_task.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import org.zajry.farm_cultivation_task.service.ITaskInfoService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        List<TaskInfo> list = taskInfoService.selectTaskInfoList(new TaskInfo());
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", list.size());
        stats.put("pending", countByStatus(list, "0"));
        stats.put("processing", countByStatus(list, "1"));
        stats.put("completed", countByStatus(list, "2"));
        stats.put("overdue", countByStatus(list, "3"));
        stats.put("inspection", countByStatus(list, "4"));
        stats.put("rejected", countByStatus(list, "5"));
        return Result.success(stats);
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

    private long countByStatus(List<TaskInfo> list, String status) {
        return list.stream().filter(item -> status.equals(item.getStatus())).count();
    }
}
