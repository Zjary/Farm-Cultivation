package org.zajry.farm_cultivation_task.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_task.domain.TaskInspection;
import java.util.List;

/**
 * 任务验收记录Mapper接口
 */
@Mapper
public interface TaskInspectionMapper {
    TaskInspection selectTaskInspectionById(Long inspectionId);
    List<TaskInspection> selectTaskInspectionList(TaskInspection taskInspection);
    int insertTaskInspection(TaskInspection taskInspection);
    int updateTaskInspection(TaskInspection taskInspection);
    int deleteTaskInspectionById(Long inspectionId);
}
