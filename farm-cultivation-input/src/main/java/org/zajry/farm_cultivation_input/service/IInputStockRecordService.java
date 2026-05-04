package org.zajry.farm_cultivation_input.service;

import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import java.util.List;

/**
 * 库存流水Service接口
 */
public interface IInputStockRecordService {
    InputStockRecord selectStockRecordById(Long recordId);
    List<InputStockRecord> selectStockRecordList(InputStockRecord stockRecord);
    long countStockRecordList(InputStockRecord stockRecord);
    int insertStockRecord(InputStockRecord stockRecord);
    int updateStockRecord(InputStockRecord stockRecord);
    int deleteStockRecordById(Long recordId);
}
