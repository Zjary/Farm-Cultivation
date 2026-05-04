package org.zajry.farm_cultivation_plant.service;

import org.zajry.farm_cultivation_plant.domain.PlantPlanAudit;

import java.util.List;

public interface IPlantPlanAuditService {
    PlantPlanAudit selectById(Long auditId);

    List<PlantPlanAudit> selectList(PlantPlanAudit query);
    long countList(PlantPlanAudit query);

    int insert(PlantPlanAudit row);
}
