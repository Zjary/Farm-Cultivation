package org.zajry.farm_cultivation_plant.service;

import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;

import java.util.List;

public interface IPlantPlanService {
    PlantPlan selectPlantPlanById(Long planId);

    List<PlantPlan> selectPlantPlanList(PlantPlan plantPlan);
    long countPlantPlanList(PlantPlan plantPlan);

    int insertPlantPlan(PlantPlan plantPlan);

    int updatePlantPlan(PlantPlan plantPlan);

    int deletePlantPlanById(Long planId);

    /** 仅更新状态（如提交审核、归档等） */
    int updatePlanStatus(Long planId, String status);
}
