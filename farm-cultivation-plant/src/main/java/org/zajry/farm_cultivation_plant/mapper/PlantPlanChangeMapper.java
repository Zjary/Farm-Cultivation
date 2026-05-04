package org.zajry.farm_cultivation_plant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_plant.domain.PlantPlanChange;

import java.util.List;

@Mapper
public interface PlantPlanChangeMapper {

    PlantPlanChange selectById(Long changeId);

    List<PlantPlanChange> selectList(PlantPlanChange query);
    long countList(PlantPlanChange query);

    int insert(PlantPlanChange row);

    int update(PlantPlanChange row);
}
