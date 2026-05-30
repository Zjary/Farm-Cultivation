package org.zajry.farm_cultivation_task.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import org.zajry.farm_cultivation_task.domain.TaskInspection;
import org.zajry.farm_cultivation_task.mapper.TaskInfoMapper;
import org.zajry.farm_cultivation_task.mapper.TaskInspectionMapper;
import org.zajry.farm_cultivation_task.service.ITaskInspectionService;

import java.util.List;

/**
 * 任务验收记录Service业务层处理（验收后同步更新农事任务状态：通过→已完成，不通过→验收不通过）
 */
@Service
public class TaskInspectionServiceImpl implements ITaskInspectionService {
    @Autowired
    private TaskInspectionMapper taskInspectionMapper;

    @Autowired
    private TaskInfoMapper taskInfoMapper;

    @Override
    public TaskInspection selectTaskInspectionById(Long inspectionId) {
        return taskInspectionMapper.selectTaskInspectionById(inspectionId);
    }

    @Override
    public List<TaskInspection> selectTaskInspectionList(TaskInspection taskInspection) {
        return taskInspectionMapper.selectTaskInspectionList(taskInspection);
    }

    @Override
    public int insertTaskInspection(TaskInspection taskInspection) {
        if (taskInspection.getStatus() == null || taskInspection.getStatus().isBlank()) {
            taskInspection.setStatus("2"); // 默认待审核
        }
        if (taskInspection.getInspectionTime() == null) {
            taskInspection.setInspectionTime(new java.util.Date());
        }
        int rows = taskInspectionMapper.insertTaskInspection(taskInspection);
        syncTaskStatus(taskInspection, rows);
        return rows;
    }

    @Override
    public int updateTaskInspection(TaskInspection taskInspection) {
        int rows = taskInspectionMapper.updateTaskInspection(taskInspection);
        // 前端审核时只传 inspectionId + status，补全 taskId 再同步
        if (rows > 0 && taskInspection.getTaskId() == null && taskInspection.getInspectionId() != null) {
            TaskInspection full = taskInspectionMapper.selectTaskInspectionById(taskInspection.getInspectionId());
            if (full != null) {
                taskInspection.setTaskId(full.getTaskId());
            }
        }
        syncTaskStatus(taskInspection, rows);
        return rows;
    }

    @Override
    public int deleteTaskInspectionById(Long inspectionId) {
        return taskInspectionMapper.deleteTaskInspectionById(inspectionId);
    }

    private void syncTaskStatus(TaskInspection taskInspection, int rows) {
        if (rows <= 0 || taskInspection.getTaskId() == null) {
            return;
        }
        // 待审核状态不同步任务状态
        if ("2".equals(taskInspection.getStatus())) {
            return;
        }
        TaskInfo update = new TaskInfo();
        update.setTaskId(taskInspection.getTaskId());
        if ("0".equals(taskInspection.getStatus())) {
            update.setStatus("2"); // 验收通过 → 任务完成
        } else {
            update.setStatus("5"); // 验收不通过
        }
        taskInfoMapper.updateTaskInfo(update);
    }
}

