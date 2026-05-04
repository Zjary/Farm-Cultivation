package org.zajry.farm_cultivation_input.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import java.util.List;

/**
 * 库存流水Mapper接口
 */
@Mapper
public interface InputStockRecordMapper {
    InputStockRecord selectStockRecordById(Long recordId);
    List<InputStockRecord> selectStockRecordList(InputStockRecord stockRecord);
    long countStockRecordList(InputStockRecord stockRecord);
    int insertStockRecord(InputStockRecord stockRecord);
    int updateStockRecord(InputStockRecord stockRecord);
    int deleteStockRecordById(Long recordId);
}
