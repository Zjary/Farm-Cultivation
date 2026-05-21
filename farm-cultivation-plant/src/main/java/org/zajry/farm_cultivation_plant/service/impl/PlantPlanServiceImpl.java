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

    @Override
    public long countPlantPlanList(PlantPlan plantPlan) {
        return plantPlanMapper.countPlantPlanList(plantPlan);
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
        if (plan.getSeedCropId() != null) {
            try {
                Result<?> seedCropResult = baseCropClient.getInfo(plan.getSeedCropId());
                if (seedCropResult != null && seedCropResult.getCode() == 200 && seedCropResult.getData() != null) {
                    plan.setSeedCrop((org.zajry.farm_cultivation_common.domain.base.BaseCrop) seedCropResult.getData());
                }
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public int insertPlantPlan(PlantPlan plantPlan) {
        validatePlanReferences(plantPlan);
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
        PlantPlan current = plantPlanMapper.selectPlantPlanById(plantPlan.getPlanId());
        if (current == null) {
            throw new IllegalArgumentException("种植计划不存在");
        }
        if (!"0".equals(current.getStatus()) && !"1".equals(current.getStatus()) && !"4".equals(current.getStatus())) {
            throw new IllegalArgumentException("当前计划状态不允许直接编辑，请通过计划变更流程处理");
        }
        validatePlanReferences(plantPlan);
        plantPlan.setUpdateTime(new Date());
        return plantPlanMapper.updatePlantPlan(plantPlan);
    }

    @Override
    public int deletePlantPlanById(Long planId) {
        PlantPlan current = plantPlanMapper.selectPlantPlanById(planId);
        if (current == null) {
            throw new IllegalArgumentException("种植计划不存在");
        }
        if (!"0".equals(current.getStatus()) && !"1".equals(current.getStatus()) && !"4".equals(current.getStatus())) {
            throw new IllegalArgumentException("仅草稿、审核中或已驳回计划允许删除");
        }
        return plantPlanMapper.deletePlantPlanById(planId);
    }

    @Override
    public int updatePlanStatus(Long planId, String status) {
        PlantPlan current = plantPlanMapper.selectPlantPlanById(planId);
        if (current == null) {
            throw new IllegalArgumentException("种植计划不存在");
        }
        if (!isAllowedStatusTransition(current.getStatus(), status)) {
            throw new IllegalArgumentException("当前计划状态不允许流转到目标状态");
        }
        PlantPlan p = new PlantPlan();
        p.setPlanId(planId);
        p.setStatus(status);
        p.setUpdateTime(new Date());
        return plantPlanMapper.updatePlantPlan(p);
    }

    private boolean isAllowedStatusTransition(String currentStatus, String targetStatus) {
        if (currentStatus == null || targetStatus == null || currentStatus.equals(targetStatus)) {
            return false;
        }
        switch (currentStatus) {
            case "0":
                return "1".equals(targetStatus);
            case "1":
                return false;
            case "2":
                return "3".equals(targetStatus) || "6".equals(targetStatus);
            case "3":
                return "5".equals(targetStatus);
            case "4":
                return "1".equals(targetStatus);
            default:
                return false;
        }
    }

    private void validatePlanReferences(PlantPlan plantPlan) {
        if (plantPlan.getCropId() == null) {
            throw new IllegalArgumentException("请选择作物");
        }
        if (plantPlan.getSeedCropId() == null) {
            throw new IllegalArgumentException("请选择种子档案");
        }
        org.zajry.farm_cultivation_common.domain.base.BaseCrop crop = fetchCrop(plantPlan.getCropId(), "作物不存在");
        if ("1".equals(crop.getCropType())) {
            throw new IllegalArgumentException("计划中的作物必须选择普通作物档案");
        }
        org.zajry.farm_cultivation_common.domain.base.BaseCrop seedCrop = fetchCrop(plantPlan.getSeedCropId(), "种子档案不存在");
        if (!"1".equals(seedCrop.getCropType())) {
            throw new IllegalArgumentException("请选择有效的种子档案");
        }
    }

    private org.zajry.farm_cultivation_common.domain.base.BaseCrop fetchCrop(Long cropId, String errorMessage) {
        try {
            Result<org.zajry.farm_cultivation_common.domain.base.BaseCrop> cropResult = baseCropClient.getInfo(cropId);
            if (cropResult != null && cropResult.getCode() != null && cropResult.getCode() == 200 && cropResult.getData() != null) {
                return cropResult.getData();
            }
        } catch (Exception ignored) {
        }
        throw new IllegalArgumentException(errorMessage);
    }
}
