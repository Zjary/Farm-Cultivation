package org.zajry.farm_cultivation_plant.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_plant.domain.HarvestRecord;

import java.util.List;

@Mapper
public interface HarvestRecordMapper {
    HarvestRecord selectHarvestRecordById(Long harvestId);

    List<HarvestRecord> selectHarvestRecordList(HarvestRecord harvestRecord);

    long countHarvestRecordList(HarvestRecord harvestRecord);

    int insertHarvestRecord(HarvestRecord harvestRecord);

    int updateHarvestRecord(HarvestRecord harvestRecord);

    int deleteHarvestRecordById(Long harvestId);
}
