package org.zajry.farm_cultivation_plant.service;

import org.zajry.farm_cultivation_plant.domain.HarvestRecord;

import java.util.List;

public interface IHarvestRecordService {
    HarvestRecord selectHarvestRecordById(Long harvestId);

    List<HarvestRecord> selectHarvestRecordList(HarvestRecord harvestRecord);

    long countHarvestRecordList(HarvestRecord harvestRecord);

    int insertHarvestRecord(HarvestRecord harvestRecord);

    int updateHarvestRecord(HarvestRecord harvestRecord);

    int finishHarvestRecord(Long harvestId);

    int deleteHarvestRecordById(Long harvestId);
}
