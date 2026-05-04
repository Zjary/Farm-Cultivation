package org.zajry.farm_cultivation_task.service;

import org.zajry.farm_cultivation_task.domain.TaskInspection;
import java.util.List;

/**
 * 任务验收记录Service接口
 */
public interface ITaskInspectionService {
    TaskInspection selectTaskInspectionById(Long inspectionId);
    List<TaskInspection> selectTaskInspectionList(TaskInspection taskInspection);
    int insertTaskInspection(TaskInspection taskInspection);
    int updateTaskInspection(TaskInspection taskInspection);
    int deleteTaskInspectionById(Long inspectionId);
}
