package org.zajry.farm_cultivation_task.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_task.domain.TaskInspection;
import org.zajry.farm_cultivation_task.mapper.TaskInspectionMapper;
import org.zajry.farm_cultivation_task.service.ITaskInspectionService;
import java.util.List;

/**
 * 任务验收记录Service业务层处理
 */
@Service
public class TaskInspectionServiceImpl implements ITaskInspectionService {
    @Autowired
    private TaskInspectionMapper taskInspectionMapper;

    @Override
    public TaskInspection selectTaskInspectionById(Long inspectionId) {
        return taskInspectionMapper.selectTaskInspectionById(inspectionId);
    }

    @Override
    public List<TaskInspection> selectTaskInspectionList(TaskInspection taskInspection) {
        return taskInspectionMapper.selectTaskInspectionList(taskInspection);
    }

    @Override
    public int insertTaskInspection(TaskInspection taskInspection) {
        return taskInspectionMapper.insertTaskInspection(taskInspection);
    }
}
