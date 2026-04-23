package org.zajry.farm_cultivation_plant.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.zajry.example.client.BaseCropClient;
import org.zajry.example.client.BasePlotClient;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import org.zajry.farm_cultivation_plant.mapper.PlantPlanMapper;
import org.zajry.farm_cultivation_plant.service.IPlantPlanService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PlantPlanServiceImpl implements IPlantPlanService {

    @Autowired
    private PlantPlanMapper plantPlanMapper;

    @Lazy
    @Autowired
    private BasePlotClient basePlotClient;

    @Autowired
    private BaseCropClient baseCropClient;

    @Override
    public PlantPlan selectPlantPlanById(Long planId) {
        PlantPlan plantPlan = plantPlanMapper.selectPlantPlanById(planId);
        if (plantPlan != null) {
            fillPlotCrop(plantPlan);
        }
        return plantPlan;
    }

    @Override
    public List<PlantPlan> selectPlantPlanList(PlantPlan plantPlan) {
        List<PlantPlan> list = plantPlanMapper.selectPlantPlanList(plantPlan);
        for (PlantPlan plan : list) {
            fillPlotCrop(plan);
        }
        return list;
    }

    private void fillPlotCrop(PlantPlan plan) {
        if (plan.getPlotId() != null) {
            try {
                Result<?> plotResult = basePlotClient.getInfo(plan.getPlotId());
                if (plotResult != null && plotResult.getCode() == 200 && plotResult.getData() != null) {
                    plan.setPlot((org.zajry.farm_cultivation_common.domain.base.BasePlot) plotResult.getData());
                }
            } catch (Exception ignored) {
            }
        }
        if (plan.getCropId() != null) {
            try {
                Result<?> cropResult = baseCropClient.getInfo(plan.getCropId());
                if (cropResult != null && cropResult.getCode() == 200 && cropResult.getData() != null) {
                    plan.setCrop((org.zajry.farm_cultivation_common.domain.base.BaseCrop) cropResult.getData());
                }
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public int insertPlantPlan(PlantPlan plantPlan) {
        if (plantPlan.getPlanNo() == null || plantPlan.getPlanNo().isBlank()) {
            String suffix = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                    + ThreadLocalRandom.current().nextInt(1000, 9999);
            plantPlan.setPlanNo("PP" + suffix);
        }
        if (plantPlan.getStatus() == null || plantPlan.getStatus().isBlank()) {
            plantPlan.setStatus("0");
        }
        if (plantPlan.getDelFlag() == null || plantPlan.getDelFlag().isBlank()) {
            plantPlan.setDelFlag("0");
        }
        if (plantPlan.getYear() == null) {
            plantPlan.setYear(LocalDate.now().getYear());
        }
        if (plantPlan.getSeason() == null) {
            plantPlan.setSeason("");
        }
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

    @Override
    public int updatePlanStatus(Long planId, String status) {
        PlantPlan p = new PlantPlan();
        p.setPlanId(planId);
        p.setStatus(status);
        p.setUpdateTime(new Date());
        return plantPlanMapper.updatePlantPlan(p);
    }
}
