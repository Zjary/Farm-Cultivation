package org.zajry.farm_cultivation_input.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_common.domain.input.InputUsageRecord;
import org.zajry.farm_cultivation_input.mapper.InputUsageRecordMapper;
import org.zajry.farm_cultivation_input.service.IInputUsageRecordService;
import java.util.List;

/**
 * 投入品使用记录Service业务层处理
 */
@Service
public class InputUsageRecordServiceImpl implements IInputUsageRecordService {
    @Autowired
    private InputUsageRecordMapper inputUsageRecordMapper;

    @Override
    public InputUsageRecord selectUsageRecordById(Long usageId) {
        return inputUsageRecordMapper.selectUsageRecordById(usageId);
    }

    @Override
    public List<InputUsageRecord> selectUsageRecordList(InputUsageRecord usageRecord) {
        return inputUsageRecordMapper.selectUsageRecordList(usageRecord);
    }

    @Override
    public int insertUsageRecord(InputUsageRecord usageRecord) {
        return inputUsageRecordMapper.insertUsageRecord(usageRecord);
    }
}
