package org.zajry.farm_cultivation_plant.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import org.zajry.farm_cultivation_plant.domain.PlantPlanAudit;
import org.zajry.farm_cultivation_plant.mapper.PlantPlanAuditMapper;
import org.zajry.farm_cultivation_plant.mapper.PlantPlanMapper;
import org.zajry.farm_cultivation_plant.service.IPlantPlanAuditService;

import java.util.List;

/**
 * 计划审核：通过后计划状态→执行中(2)，驳回→已驳回(4)
 */
@Service
public class PlantPlanAuditServiceImpl implements IPlantPlanAuditService {

    @Autowired
    private PlantPlanAuditMapper plantPlanAuditMapper;

    @Autowired
    private PlantPlanMapper plantPlanMapper;

    @Override
    public PlantPlanAudit selectById(Long auditId) {
        return plantPlanAuditMapper.selectById(auditId);
    }

    @Override
    public List<PlantPlanAudit> selectList(PlantPlanAudit query) {
        return plantPlanAuditMapper.selectList(query);
    }

    @Override
    public long countList(PlantPlanAudit query) {
        return plantPlanAuditMapper.countList(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insert(PlantPlanAudit row) {
        if (row.getPlanId() == null) {
            throw new IllegalArgumentException("计划ID不能为空");
        }
        if (!"1".equals(row.getAuditStatus()) && !"2".equals(row.getAuditStatus())) {
            throw new IllegalArgumentException("审核结论仅支持通过或驳回");
        }

        PlantPlan current = plantPlanMapper.selectPlantPlanById(row.getPlanId());
        if (current == null) {
            throw new IllegalArgumentException("种植计划不存在");
        }
        if (!"1".equals(current.getStatus())) {
            throw new IllegalArgumentException("仅审核中的计划允许登记审核");
        }

        int n = plantPlanAuditMapper.insert(row);
        if (n > 0) {
            PlantPlan upd = new PlantPlan();
            upd.setPlanId(row.getPlanId());
            if ("1".equals(row.getAuditStatus())) {
                upd.setStatus("2");
            } else {
                upd.setStatus("4");
            }
            plantPlanMapper.updatePlantPlan(upd);
        }
        return n;
    }
}
