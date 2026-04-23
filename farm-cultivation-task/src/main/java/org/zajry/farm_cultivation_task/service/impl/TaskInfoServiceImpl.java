package org.zajry.farm_cultivation_task.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import org.zajry.farm_cultivation_task.mapper.TaskInfoMapper;
import org.zajry.farm_cultivation_task.service.ITaskInfoService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 农事任务Service业务层处理（与 farm_task.sql 中 task_info 一致）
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
        if (taskInfo.getTaskNo() == null || taskInfo.getTaskNo().isBlank()) {
            String suffix = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    + ThreadLocalRandom.current().nextInt(100, 999);
            taskInfo.setTaskNo("RW" + suffix);
        }
        if (taskInfo.getStatus() == null || taskInfo.getStatus().isBlank()) {
            taskInfo.setStatus("0");
        }
        return taskInfoMapper.insertTaskInfo(taskInfo);
    }

    @Override
    public int updateTaskInfo(TaskInfo taskInfo) {
        return taskInfoMapper.updateTaskInfo(taskInfo);
    }

    @Override
    public int deleteTaskInfoById(Long taskId) {
        return taskInfoMapper.deleteTaskInfoById(taskId);
    }
}
