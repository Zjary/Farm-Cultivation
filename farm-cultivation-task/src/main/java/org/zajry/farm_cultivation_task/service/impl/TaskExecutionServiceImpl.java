package org.zajry.farm_cultivation_task.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_task.domain.TaskExecution;
import org.zajry.farm_cultivation_task.mapper.TaskExecutionMapper;
import org.zajry.farm_cultivation_task.service.ITaskExecutionService;
import java.util.List;

/**
 * 任务执行反馈Service业务层处理
 */
@Service
public class TaskExecutionServiceImpl implements ITaskExecutionService {
    @Autowired
    private TaskExecutionMapper taskExecutionMapper;

    @Override
    public TaskExecution selectTaskExecutionById(Long executionId) {
        return taskExecutionMapper.selectTaskExecutionById(executionId);
    }

    @Override
    public List<TaskExecution> selectTaskExecutionList(TaskExecution taskExecution) {
        return taskExecutionMapper.selectTaskExecutionList(taskExecution);
    }

    @Override
    public int insertTaskExecution(TaskExecution taskExecution) {
        return taskExecutionMapper.insertTaskExecution(taskExecution);
    }

    @Override
    public int updateTaskExecution(TaskExecution taskExecution) {
        return taskExecutionMapper.updateTaskExecution(taskExecution);
    }

    @Override
    public int deleteTaskExecutionById(Long executionId) {
        return taskExecutionMapper.deleteTaskExecutionById(executionId);
    }
}
