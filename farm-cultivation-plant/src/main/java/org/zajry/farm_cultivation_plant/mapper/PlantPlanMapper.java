package org.zajry.farm_cultivation_plant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import java.util.List;

/**
 * 种植计划 Mapper 接口
 */
@Mapper
public interface PlantPlanMapper {
    /**
     * 查询种植计划
     */
    PlantPlan selectPlantPlanById(Long planId);

    /**
     * 查询种植计划列表
     */
    List<PlantPlan> selectPlantPlanList(PlantPlan plantPlan);
    long countPlantPlanList(PlantPlan plantPlan);

    /**
     * 新增种植计划
     */
    int insertPlantPlan(PlantPlan plantPlan);

    /**
     * 修改种植计划
     */
    int updatePlantPlan(PlantPlan plantPlan);

    /**
     * 删除种植计划
     */
    int deletePlantPlanById(Long planId);
}
