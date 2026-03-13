package org.zajry.farm_cultivation_input.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import org.zajry.farm_cultivation_input.mapper.InputStockRecordMapper;
import org.zajry.farm_cultivation_input.service.IInputStockRecordService;
import java.util.List;

/**
 * 库存流水Service业务层处理
 */
@Service
public class InputStockRecordServiceImpl implements IInputStockRecordService {
    @Autowired
    private InputStockRecordMapper inputStockRecordMapper;

    @Override
    public InputStockRecord selectStockRecordById(Long recordId) {
        return inputStockRecordMapper.selectStockRecordById(recordId);
    }

    @Override
    public List<InputStockRecord> selectStockRecordList(InputStockRecord stockRecord) {
        return inputStockRecordMapper.selectStockRecordList(stockRecord);
    }

    @Override
    public int insertStockRecord(InputStockRecord stockRecord) {
        return inputStockRecordMapper.insertStockRecord(stockRecord);
    }
}
