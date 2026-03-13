package org.zajry.farm_cultivation_task.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_task.domain.TaskInfo;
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
        return taskInfoMapper.updateTaskInfo(taskInfo);
    }

    @Override
    public int deleteTaskInfoById(Long taskId) {
        return taskInfoMapper.deleteTaskInfoById(taskId);
    }
}
