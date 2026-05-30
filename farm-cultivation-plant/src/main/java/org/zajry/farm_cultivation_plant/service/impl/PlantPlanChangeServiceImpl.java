package org.zajry.farm_cultivation_plant.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import org.zajry.farm_cultivation_plant.domain.PlantPlanChange;
import org.zajry.farm_cultivation_plant.mapper.PlantPlanMapper;
import org.zajry.farm_cultivation_plant.mapper.PlantPlanChangeMapper;
import org.zajry.farm_cultivation_plant.service.IPlantPlanChangeService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class PlantPlanChangeServiceImpl implements IPlantPlanChangeService {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private PlantPlanChangeMapper plantPlanChangeMapper;

    @Autowired
    private PlantPlanMapper plantPlanMapper;

    @Override
    public PlantPlanChange selectById(Long changeId) {
        return plantPlanChangeMapper.selectById(changeId);
    }

    @Override
    public List<PlantPlanChange> selectList(PlantPlanChange query) {
        return plantPlanChangeMapper.selectList(query);
    }

    @Override
    public long countList(PlantPlanChange query) {
        return plantPlanChangeMapper.countList(query);
    }

    @Override
    public int insert(PlantPlanChange row) {
        PlantPlan current = plantPlanMapper.selectPlantPlanById(row.getPlanId());
        if (current == null) {
            throw new IllegalArgumentException("种植计划不存在");
        }
        if (!"2".equals(current.getStatus())) {
            throw new IllegalArgumentException("仅执行中的计划允许发起变更");
        }
        validateChangePayload(row.getChangeContent());
        if (row.getStatus() == null || row.getStatus().isEmpty()) {
            row.setStatus("0");
        }
        return plantPlanChangeMapper.insert(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(PlantPlanChange row) {
        PlantPlanChange currentChange = plantPlanChangeMapper.selectById(row.getChangeId());
        if (currentChange == null) {
            throw new IllegalArgumentException("计划变更不存在");
        }
        if (row.getStatus() != null && !row.getStatus().isBlank()) {
            if (!"0".equals(currentChange.getStatus())) {
                throw new IllegalArgumentException("仅待审核的变更允许更新状态");
            }
            if (!"1".equals(row.getStatus()) && !"2".equals(row.getStatus())) {
                throw new IllegalArgumentException("变更状态仅允许更新为已生效或已驳回");
            }
            if ("1".equals(row.getStatus())) {
                applyChangeToPlan(currentChange);
            }
        }
        return plantPlanChangeMapper.update(row);
    }

    private void applyChangeToPlan(PlantPlanChange change) {
        PlantPlan currentPlan = plantPlanMapper.selectPlantPlanById(change.getPlanId());
        if (currentPlan == null) {
            throw new IllegalArgumentException("关联种植计划不存在");
        }
        if (!"2".equals(currentPlan.getStatus())) {
            throw new IllegalArgumentException("仅执行中的计划允许生效变更");
        }

        try {
            JsonNode root = OBJECT_MAPPER.readTree(change.getChangeContent());
            JsonNode fields = root.path("fields");
            if (fields.isMissingNode() || fields.isNull() || !fields.fieldNames().hasNext()) {
                throw new IllegalArgumentException("变更内容缺少可应用字段");
            }

            PlantPlan patch = new PlantPlan();
            patch.setPlanId(change.getPlanId());
            patch.setUpdateTime(new Date());

            if (fields.hasNonNull("plotId")) {
                patch.setPlotId(fields.get("plotId").asLong());
            }
            if (fields.hasNonNull("planName")) {
                patch.setPlanName(fields.get("planName").asText());
            }
            if (fields.hasNonNull("cropId")) {
                patch.setCropId(fields.get("cropId").asLong());
            }
            if (fields.hasNonNull("season")) {
                patch.setSeason(fields.get("season").asText());
            }
            if (fields.hasNonNull("expectedArea")) {
                patch.setExpectedArea(new BigDecimal(fields.get("expectedArea").asText()));
            }
            if (fields.hasNonNull("expectedYield")) {
                patch.setExpectedYield(new BigDecimal(fields.get("expectedYield").asText()));
            }
            if (fields.hasNonNull("startTime")) {
                patch.setStartTime(toDate(fields.get("startTime").asText()));
            }
            if (fields.hasNonNull("endTime")) {
                patch.setEndTime(toDate(fields.get("endTime").asText()));
            }
            if (fields.hasNonNull("remark")) {
                patch.setRemark(fields.get("remark").asText());
            }

            plantPlanMapper.updatePlantPlan(patch);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("变更内容格式不正确，无法回写主计划");
        }
    }

    private void validateChangePayload(String changeContent) {
        try {
            JsonNode root = OBJECT_MAPPER.readTree(changeContent);
            JsonNode fields = root.path("fields");
            if (fields.isMissingNode() || fields.isNull() || !fields.fieldNames().hasNext()) {
                throw new IllegalArgumentException("请至少填写一项计划变更内容");
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("计划变更内容格式不正确");
        }
    }

    private Date toDate(String dateText) {
        return Date.from(LocalDate.parse(dateText).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
