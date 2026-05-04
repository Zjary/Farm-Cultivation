package org.zajry.farm_cultivation_task.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_task.domain.TaskExecution;
import java.util.List;

/**
 * 任务执行反馈Mapper接口
 */
@Mapper
public interface TaskExecutionMapper {
    TaskExecution selectTaskExecutionById(Long executionId);
    List<TaskExecution> selectTaskExecutionList(TaskExecution taskExecution);
    int insertTaskExecution(TaskExecution taskExecution);
    int updateTaskExecution(TaskExecution taskExecution);
    int deleteTaskExecutionById(Long executionId);
}
