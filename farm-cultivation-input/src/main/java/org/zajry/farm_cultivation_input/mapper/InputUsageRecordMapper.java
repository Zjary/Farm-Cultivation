package org.zajry.farm_cultivation_input.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_common.domain.input.InputUsageRecord;
import java.util.List;

/**
 * 投入品使用记录Mapper接口
 */
@Mapper
public interface InputUsageRecordMapper {
    InputUsageRecord selectUsageRecordById(Long usageId);
    List<InputUsageRecord> selectUsageRecordList(InputUsageRecord usageRecord);
    int insertUsageRecord(InputUsageRecord usageRecord);
}
