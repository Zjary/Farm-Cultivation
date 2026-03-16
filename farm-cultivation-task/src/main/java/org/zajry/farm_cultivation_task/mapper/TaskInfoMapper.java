package org.zajry.farm_cultivation_task.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import java.util.List;

/**
 * 农事任务Mapper接口
 */
@Mapper
public interface TaskInfoMapper {
    TaskInfo selectTaskInfoById(Long taskId);
    List<TaskInfo> selectTaskInfoList(TaskInfo taskInfo);
    int insertTaskInfo(TaskInfo taskInfo);
    int updateTaskInfo(TaskInfo taskInfo);
    int deleteTaskInfoById(Long taskId);
}
