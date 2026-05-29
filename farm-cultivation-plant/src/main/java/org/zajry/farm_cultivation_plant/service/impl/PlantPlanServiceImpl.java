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
        if (plantPlan.getPlotId() != null) {
            validatePlotAvailable(plantPlan.getPlotId(), null);
        }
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
        int rows = plantPlanMapper.insertPlantPlan(plantPlan);
        if (rows > 0 && plantPlan.getPlotId() != null && "2".equals(plantPlan.getStatus())) {
            updatePlotStatus(plantPlan.getPlotId(), "1");
        }
        return rows;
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
        Long oldPlotId = current.getPlotId();
        Long newPlotId = plantPlan.getPlotId() != null ? plantPlan.getPlotId() : oldPlotId;
        if (newPlotId != null && !newPlotId.equals(oldPlotId)) {
            validatePlotAvailable(newPlotId, plantPlan.getPlanId());
        }
        plantPlan.setUpdateTime(new Date());
        int rows = plantPlanMapper.updatePlantPlan(plantPlan);
        if (rows > 0) {
            if (oldPlotId != null && !oldPlotId.equals(newPlotId)) {
                releasePlotIfUnused(oldPlotId, plantPlan.getPlanId());
            }
            if (newPlotId != null && !newPlotId.equals(oldPlotId)) {
                if ("2".equals(current.getStatus())) {
                    updatePlotStatus(newPlotId, "1");
                }
            }
        }
        return rows;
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
        int rows = plantPlanMapper.deletePlantPlanById(planId);
        if (rows > 0 && current.getPlotId() != null) {
            releasePlotIfUnused(current.getPlotId(), planId);
        }
        return rows;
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
        int rows = plantPlanMapper.updatePlantPlan(p);
        if (rows > 0 && current.getPlotId() != null) {
            if ("2".equals(status)) {
                updatePlotStatus(current.getPlotId(), "1");
            } else if ("3".equals(status) || "6".equals(status)) {
                releasePlotIfUnused(current.getPlotId(), planId);
            }
        }
        return rows;
    }

    private boolean isAllowedStatusTransition(String currentStatus, String targetStatus) {
        if (currentStatus == null || targetStatus == null || currentStatus.equals(targetStatus)) {
            return false;
        }
        switch (currentStatus) {
            case "0":
                return "1".equals(targetStatus);
            case "1":
                return "2".equals(targetStatus);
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

    private void validatePlotAvailable(Long plotId, Long excludePlanId) {
        org.zajry.farm_cultivation_common.domain.base.BasePlot plot = fetchPlot(plotId);
        if ("0".equals(plot.getStatus())) {
            return;
        }
        if ("1".equals(plot.getStatus()) && excludePlanId != null && !hasOtherActivePlans(plotId, excludePlanId)) {
            return;
        }
        throw new IllegalArgumentException("所选地块不是空闲状态，无法绑定种植计划");
    }

    private org.zajry.farm_cultivation_common.domain.base.BasePlot fetchPlot(Long plotId) {
        try {
            Result<org.zajry.farm_cultivation_common.domain.base.BasePlot> plotResult = basePlotClient.getInfo(plotId);
            if (plotResult != null && plotResult.getCode() != null && plotResult.getCode() == 200 && plotResult.getData() != null) {
                return plotResult.getData();
            }
        } catch (Exception ignored) {
        }
        throw new IllegalArgumentException("地块不存在");
    }

    private void updatePlotStatus(Long plotId, String status) {
        org.zajry.farm_cultivation_common.domain.base.BasePlot plot = new org.zajry.farm_cultivation_common.domain.base.BasePlot();
        plot.setPlotId(plotId);
        plot.setStatus(status);
        Result<Integer> result = basePlotClient.updateStatus(plot);
        if (result == null || result.getCode() == null || result.getCode() != 200) {
            throw new IllegalArgumentException("更新地块状态失败");
        }
    }

    private void releasePlotIfUnused(Long plotId, Long excludePlanId) {
        if (hasOtherActivePlans(plotId, excludePlanId)) {
            return;
        }
        updatePlotStatus(plotId, "0");
    }

    private boolean hasOtherActivePlans(Long plotId, Long excludePlanId) {
        PlantPlan query = new PlantPlan();
        query.setPlotId(plotId);
        List<PlantPlan> plans = plantPlanMapper.selectPlantPlanList(query);
        if (plans == null || plans.isEmpty()) {
            return false;
        }
        for (PlantPlan plan : plans) {
            if (plan.getPlanId() != null && plan.getPlanId().equals(excludePlanId)) {
                continue;
            }
            if (!"0".equals(plan.getDelFlag())) {
                continue;
            }
            String status = plan.getStatus();
            if ("2".equals(status)) {
                return true;
            }
        }
        return false;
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
