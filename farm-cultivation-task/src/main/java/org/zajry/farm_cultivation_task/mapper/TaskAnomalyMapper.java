package org.zajry.farm_cultivation_task.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_task.domain.TaskAnomaly;
import java.util.List;

/**
 * 异常上报记录Mapper接口
 */
@Mapper
public interface TaskAnomalyMapper {
    TaskAnomaly selectTaskAnomalyById(Long anomalyId);
    List<TaskAnomaly> selectTaskAnomalyList(TaskAnomaly taskAnomaly);
    int insertTaskAnomaly(TaskAnomaly taskAnomaly);
    int updateTaskAnomaly(TaskAnomaly taskAnomaly);
    int deleteTaskAnomalyById(Long anomalyId);
}
