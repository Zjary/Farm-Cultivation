package org.zajry.farm_cultivation_plant.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.zajry.example.client.BasePlotClient;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.base.BasePlot;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import org.zajry.farm_cultivation_plant.domain.HarvestRecord;
import org.zajry.farm_cultivation_plant.mapper.HarvestRecordMapper;
import org.zajry.farm_cultivation_plant.mapper.PlantPlanMapper;
import org.zajry.farm_cultivation_plant.service.IHarvestRecordService;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class HarvestRecordServiceImpl implements IHarvestRecordService {

    @Lazy
    @Autowired
    private BasePlotClient basePlotClient;

    @Autowired
    private HarvestRecordMapper harvestRecordMapper;

    @Autowired
    private PlantPlanMapper plantPlanMapper;

    @Override
    public HarvestRecord selectHarvestRecordById(Long harvestId) {
        return harvestRecordMapper.selectHarvestRecordById(harvestId);
    }

    @Override
    public List<HarvestRecord> selectHarvestRecordList(HarvestRecord harvestRecord) {
        return harvestRecordMapper.selectHarvestRecordList(harvestRecord);
    }

    @Override
    public long countHarvestRecordList(HarvestRecord harvestRecord) {
        return harvestRecordMapper.countHarvestRecordList(harvestRecord);
    }

    @Override
    public int insertHarvestRecord(HarvestRecord harvestRecord) {
        PlantPlan plan = validateAndFillPlanInfo(harvestRecord.getPlanId(), harvestRecord);
        if (harvestRecord.getHarvestNo() == null || harvestRecord.getHarvestNo().isBlank()) {
            harvestRecord.setHarvestNo(buildNo("HV"));
        }
        if (harvestRecord.getBatchNo() == null || harvestRecord.getBatchNo().isBlank()) {
            harvestRecord.setBatchNo(buildNo("HVB"));
        }
        if (harvestRecord.getHarvestDate() == null) {
            harvestRecord.setHarvestDate(new Date());
        }
        if (harvestRecord.getUnit() == null || harvestRecord.getUnit().isBlank()) {
            harvestRecord.setUnit("kg");
        }
        if (harvestRecord.getStatus() == null || harvestRecord.getStatus().isBlank()) {
            harvestRecord.setStatus("0");
        }
        if (harvestRecord.getDelFlag() == null || harvestRecord.getDelFlag().isBlank()) {
            harvestRecord.setDelFlag("0");
        }
        if (harvestRecord.getHarvestQuantity() == null || harvestRecord.getHarvestQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("采收数量必须大于 0");
        }
        if (harvestRecord.getHarvesterName() == null || harvestRecord.getHarvesterName().isBlank()) {
            throw new IllegalArgumentException("采收人不能为空");
        }
        // 采收记录默认跟随计划名称和来源作物/种子，不允许前端随意篡改。
        harvestRecord.setPlanName(plan.getPlanName());
        harvestRecord.setCreateTime(new Date());
        return harvestRecordMapper.insertHarvestRecord(harvestRecord);
    }

    @Override
    public int updateHarvestRecord(HarvestRecord harvestRecord) {
        HarvestRecord current = harvestRecordMapper.selectHarvestRecordById(harvestRecord.getHarvestId());
        if (current == null) {
            throw new IllegalArgumentException("采收记录不存在");
        }
        if ("1".equals(current.getStatus())) {
            throw new IllegalArgumentException("已完成的采收记录不允许修改");
        }
        validateAndFillPlanInfo(harvestRecord.getPlanId() == null ? current.getPlanId() : harvestRecord.getPlanId(), harvestRecord);
        if (harvestRecord.getHarvestQuantity() != null && harvestRecord.getHarvestQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("采收数量必须大于 0");
        }
        harvestRecord.setUpdateTime(new Date());
        return harvestRecordMapper.updateHarvestRecord(harvestRecord);
    }

    @Override
    public int finishHarvestRecord(Long harvestId) {
        HarvestRecord current = harvestRecordMapper.selectHarvestRecordById(harvestId);
        if (current == null) {
            throw new IllegalArgumentException("采收记录不存在");
        }
        if ("1".equals(current.getStatus())) {
            return 1;
        }
        HarvestRecord update = new HarvestRecord();
        update.setHarvestId(harvestId);
        update.setStatus("1");
        if (current.getHarvestDate() == null) {
            update.setHarvestDate(new Date());
        }
        update.setUpdateTime(new Date());
        int rows = harvestRecordMapper.updateHarvestRecord(update);
        if (rows > 0 && current.getPlotId() != null) {
            updatePlotStatus(current.getPlotId(), "2");
        }
        return rows;
    }

    private void updatePlotStatus(Long plotId, String status) {
        BasePlot plot = new BasePlot();
        plot.setPlotId(plotId);
        plot.setStatus(status);
        try {
            Result<Integer> result = basePlotClient.updateStatus(plot);
            if (result == null || result.getCode() == null || result.getCode() != 200) {
                throw new IllegalArgumentException("更新地块状态失败");
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("更新地块状态失败");
        }
    }

    @Override
    public int deleteHarvestRecordById(Long harvestId) {
        HarvestRecord current = harvestRecordMapper.selectHarvestRecordById(harvestId);
        if (current == null) {
            throw new IllegalArgumentException("采收记录不存在");
        }
        if ("1".equals(current.getStatus())) {
            throw new IllegalArgumentException("已完成的采收记录不允许删除");
        }
        return harvestRecordMapper.deleteHarvestRecordById(harvestId);
    }

    private PlantPlan validateAndFillPlanInfo(Long planId, HarvestRecord harvestRecord) {
        if (planId == null) {
            throw new IllegalArgumentException("请选择种植计划");
        }
        PlantPlan plan = plantPlanMapper.selectPlantPlanById(planId);
        if (plan == null) {
            throw new IllegalArgumentException("种植计划不存在");
        }
        if (plan.getCropId() == null) {
            throw new IllegalArgumentException("计划缺少作物信息");
        }
        if (plan.getSeedCropId() == null) {
            throw new IllegalArgumentException("计划缺少种子档案，请先补充计划种子信息");
        }
        harvestRecord.setPlanId(plan.getPlanId());
        harvestRecord.setPlotId(plan.getPlotId());
        harvestRecord.setCropId(plan.getCropId());
        harvestRecord.setSeedCropId(plan.getSeedCropId());
        return plan;
    }

    private String buildNo(String prefix) {
        return prefix + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ThreadLocalRandom.current().nextInt(100, 999);
    }
}
