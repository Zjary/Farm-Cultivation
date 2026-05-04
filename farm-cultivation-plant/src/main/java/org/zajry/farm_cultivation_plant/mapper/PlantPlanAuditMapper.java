package org.zajry.farm_cultivation_plant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_plant.domain.PlantPlanAudit;

import java.util.List;

@Mapper
public interface PlantPlanAuditMapper {

    PlantPlanAudit selectById(Long auditId);

    List<PlantPlanAudit> selectList(PlantPlanAudit query);
    long countList(PlantPlanAudit query);

    int insert(PlantPlanAudit row);
}
