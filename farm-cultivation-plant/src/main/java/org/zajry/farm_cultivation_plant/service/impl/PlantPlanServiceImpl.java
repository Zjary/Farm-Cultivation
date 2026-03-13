package org.zajry.farm_cultivation_plant.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_plant.domain.PlantPlan;
import org.zajry.farm_cultivation_plant.mapper.PlantPlanMapper;
import org.zajry.farm_cultivation_plant.service.IPlantPlanService;
import java.util.Date;
import java.util.List;

/**
 * 种植计划 Service 业务层处理
 */
@Service
public class PlantPlanServiceImpl implements IPlantPlanService {
    @Autowired
    private PlantPlanMapper plantPlanMapper;

    @Override
    public PlantPlan selectPlantPlanById(Long planId) {
        return plantPlanMapper.selectPlantPlanById(planId);
    }

    @Override
    public List<PlantPlan> selectPlantPlanList(PlantPlan plantPlan) {
        return plantPlanMapper.selectPlantPlanList(plantPlan);
    }

    @Override
    public int insertPlantPlan(PlantPlan plantPlan) {
        plantPlan.setCreateTime(new Date());
        return plantPlanMapper.insertPlantPlan(plantPlan);
    }

    @Override
    public int updatePlantPlan(PlantPlan plantPlan) {
        plantPlan.setUpdateTime(new Date());
        return plantPlanMapper.updatePlantPlan(plantPlan);
    }

    @Override
    public int deletePlantPlanById(Long planId) {
        return plantPlanMapper.deletePlantPlanById(planId);
    }
}
