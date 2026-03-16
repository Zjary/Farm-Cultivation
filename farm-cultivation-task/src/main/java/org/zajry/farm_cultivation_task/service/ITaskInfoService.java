package org.zajry.farm_cultivation_task.service;

import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import java.util.List;

/**
 * 农事任务Service接口
 */
public interface ITaskInfoService {
    TaskInfo selectTaskInfoById(Long taskId);
    List<TaskInfo> selectTaskInfoList(TaskInfo taskInfo);
    int insertTaskInfo(TaskInfo taskInfo);
    int updateTaskInfo(TaskInfo taskInfo);
    int deleteTaskInfoById(Long taskId);
}
