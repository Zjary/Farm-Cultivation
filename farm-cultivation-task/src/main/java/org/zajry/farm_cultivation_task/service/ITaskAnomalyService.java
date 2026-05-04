package org.zajry.farm_cultivation_task.service;

import org.zajry.farm_cultivation_task.domain.TaskAnomaly;
import java.util.List;

/**
 * 异常上报记录Service接口
 */
public interface ITaskAnomalyService {
    TaskAnomaly selectTaskAnomalyById(Long anomalyId);
    List<TaskAnomaly> selectTaskAnomalyList(TaskAnomaly taskAnomaly);
    int insertTaskAnomaly(TaskAnomaly taskAnomaly);
    int updateTaskAnomaly(TaskAnomaly taskAnomaly);
    int deleteTaskAnomalyById(Long anomalyId);
}
