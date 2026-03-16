package org.zajry.farm_cultivation_task.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import org.zajry.farm_cultivation_task.mapper.TaskInfoMapper;
import org.zajry.farm_cultivation_task.service.ITaskInfoService;
import java.util.List;

/**
 * 农事任务Service业务层处理
 */
@Service
public class TaskInfoServiceImpl implements ITaskInfoService {
    @Autowired
    private TaskInfoMapper taskInfoMapper;

    @Override
    public TaskInfo selectTaskInfoById(Long taskId) {
        return taskInfoMapper.selectTaskInfoById(taskId);
    }

    @Override
    public List<TaskInfo> selectTaskInfoList(TaskInfo taskInfo) {
        return taskInfoMapper.selectTaskInfoList(taskInfo);
    }

    @Override
    public int insertTaskInfo(TaskInfo taskInfo) {
        return taskInfoMapper.insertTaskInfo(taskInfo);
    }

    @Override
    public int updateTaskInfo(TaskInfo taskInfo) {
        // 如果任务状态变为"1" (执行中)，检查父任务是否已完成
        if ("1".equals(taskInfo.getStatus())) {
            TaskInfo currentTask = taskInfoMapper.selectTaskInfoById(taskInfo.getTaskId());
            if (currentTask != null && currentTask.getParentTaskId() != null) {
                TaskInfo parentTask = taskInfoMapper.selectTaskInfoById(currentTask.getParentTaskId());
                if (parentTask != null && !"2".equals(parentTask.getStatus())) {
                    throw new RuntimeException("父任务未完成，无法开始当前任务");
                }
            }
        }
        return taskInfoMapper.updateTaskInfo(taskInfo);
    }

    @Override
    public int deleteTaskInfoById(Long taskId) {
        return taskInfoMapper.deleteTaskInfoById(taskId);
    }
}
