package org.zajry.farm_cultivation_task.service;

import org.zajry.farm_cultivation_task.domain.TaskExecution;
import java.util.List;

/**
 * 任务执行反馈Service接口
 */
public interface ITaskExecutionService {
    TaskExecution selectTaskExecutionById(Long executionId);
    List<TaskExecution> selectTaskExecutionList(TaskExecution taskExecution);
    int insertTaskExecution(TaskExecution taskExecution);
    int updateTaskExecution(TaskExecution taskExecution);
    int deleteTaskExecutionById(Long executionId);
}
