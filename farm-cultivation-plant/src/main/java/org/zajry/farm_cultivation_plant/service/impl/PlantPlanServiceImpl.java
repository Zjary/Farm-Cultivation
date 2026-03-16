package org.zajry.farm_cultivation_plant.service.impl;

import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.example.client.BaseCropClient;
import org.zajry.example.client.BasePlotClient;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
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

    @Lazy  // 延迟加载，避免启动时立即调用
    @Autowired
    private BasePlotClient basePlotClient;

    @Autowired
    private BaseCropClient baseCropClient;

    @Override
    public PlantPlan selectPlantPlanById(Long planId) {
        PlantPlan plantPlan = plantPlanMapper.selectPlantPlanById(planId);
        if (plantPlan != null) {
            try {
                if (plantPlan.getPlotId() != null) {
                    Result plotResult = basePlotClient.getInfo(plantPlan.getPlotId());
                    if (plotResult != null && plotResult.getCode() == 200) {
                        plantPlan.setPlot((org.zajry.farm_cultivation_common.domain.base.BasePlot) plotResult.getData());
                    }
                }
            }
            catch (Exception e) {
                System.out.println("查询种植计划时，获取地块信息失败：" + e.getMessage());
            }

            if (plantPlan.getCropId() != null) {
                Result cropResult = baseCropClient.getInfo(plantPlan.getCropId());
                if (cropResult != null && cropResult.getCode() == 200) {
                    plantPlan.setCrop((org.zajry.farm_cultivation_common.domain.base.BaseCrop) cropResult.getData());
                }
            }
        }
        return plantPlan;
    }

    @Override
    public List<PlantPlan> selectPlantPlanList(PlantPlan plantPlan) {
        List<PlantPlan> list = plantPlanMapper.selectPlantPlanList(plantPlan);
        for (PlantPlan plan : list) {
            if (plan.getPlotId() != null) {
                try {
                    Result plotResult = basePlotClient.getInfo(plan.getPlotId());
                    if (plotResult != null && plotResult.getCode() == 200) {
                        plan.setPlot((org.zajry.farm_cultivation_common.domain.base.BasePlot) plotResult.getData());
                    }else {
                        System.out.println("无法获取地块信息，跳过: " + plan.getPlotId());
                    }
                }catch (Exception e) {
                    System.out.println("查询种植计划时，获取地块信息失败：" + e.getMessage());
                }

            }
            if (plan.getCropId() != null) {

                Result cropResult = baseCropClient.getInfo(plan.getCropId());
                if (cropResult != null && cropResult.getCode() == 200) {
                    plan.setCrop((org.zajry.farm_cultivation_common.domain.base.BaseCrop) cropResult.getData());
                }
            }
        }
        return list;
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
