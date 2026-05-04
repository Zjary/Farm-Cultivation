package org.zajry.farm_cultivation_plant.service;

import org.zajry.farm_cultivation_plant.domain.PlantPlanChange;

import java.util.List;

public interface IPlantPlanChangeService {
    PlantPlanChange selectById(Long changeId);

    List<PlantPlanChange> selectList(PlantPlanChange query);
    long countList(PlantPlanChange query);

    int insert(PlantPlanChange row);

    int update(PlantPlanChange row);
}
