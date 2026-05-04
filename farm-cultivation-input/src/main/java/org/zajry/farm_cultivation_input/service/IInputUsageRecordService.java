package org.zajry.farm_cultivation_input.service;

import org.zajry.farm_cultivation_common.domain.input.InputUsageRecord;
import java.util.List;

/**
 * 投入品使用记录Service接口
 */
public interface IInputUsageRecordService {
    InputUsageRecord selectUsageRecordById(Long usageId);
    List<InputUsageRecord> selectUsageRecordList(InputUsageRecord usageRecord);
    long countUsageRecordList(InputUsageRecord usageRecord);
    int insertUsageRecord(InputUsageRecord usageRecord);
    int updateUsageRecord(InputUsageRecord usageRecord);
    int deleteUsageRecordById(Long usageId);
}
