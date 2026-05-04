package org.zajry.farm_cultivation_task.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_task.domain.TaskAnomaly;
import org.zajry.farm_cultivation_task.mapper.TaskAnomalyMapper;
import org.zajry.farm_cultivation_task.service.ITaskAnomalyService;
import java.util.List;

/**
 * 异常上报记录Service业务层处理
 */
@Service
public class TaskAnomalyServiceImpl implements ITaskAnomalyService {
    @Autowired
    private TaskAnomalyMapper taskAnomalyMapper;

    @Override
    public TaskAnomaly selectTaskAnomalyById(Long anomalyId) {
        return taskAnomalyMapper.selectTaskAnomalyById(anomalyId);
    }

    @Override
    public List<TaskAnomaly> selectTaskAnomalyList(TaskAnomaly taskAnomaly) {
        return taskAnomalyMapper.selectTaskAnomalyList(taskAnomaly);
    }

    @Override
    public int insertTaskAnomaly(TaskAnomaly taskAnomaly) {
        return taskAnomalyMapper.insertTaskAnomaly(taskAnomaly);
    }

    @Override
    public int updateTaskAnomaly(TaskAnomaly taskAnomaly) {
        return taskAnomalyMapper.updateTaskAnomaly(taskAnomaly);
    }

    @Override
    public int deleteTaskAnomalyById(Long anomalyId) {
        return taskAnomalyMapper.deleteTaskAnomalyById(anomalyId);
    }
}
