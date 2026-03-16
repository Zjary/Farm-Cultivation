package org.zajry.farm_cultivation_plant.service;

import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import java.util.List;

/**
 * 种植计划 Service 接口
 */
public interface IPlantPlanService {
    PlantPlan selectPlantPlanById(Long planId);
    List<PlantPlan> selectPlantPlanList(PlantPlan plantPlan);
    int insertPlantPlan(PlantPlan plantPlan);
    int updatePlantPlan(PlantPlan plantPlan);
    int deletePlantPlanById(Long planId);
}
