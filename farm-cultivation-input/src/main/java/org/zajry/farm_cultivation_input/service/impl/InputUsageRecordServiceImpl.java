package org.zajry.farm_cultivation_input.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.farm_cultivation_common.domain.input.InputUsageRecord;
import org.zajry.farm_cultivation_input.domain.InputInventory;
import org.zajry.farm_cultivation_input.mapper.InputInventoryMapper;
import org.zajry.farm_cultivation_input.mapper.InputUsageRecordMapper;
import org.zajry.farm_cultivation_input.service.IInputUsageRecordService;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 投入品使用记录Service业务层处理
 */
@Service
public class InputUsageRecordServiceImpl implements IInputUsageRecordService {
    @Autowired
    private InputUsageRecordMapper inputUsageRecordMapper;

    @Autowired
    private InputInventoryMapper inputInventoryMapper;

    @Override
    public InputUsageRecord selectUsageRecordById(Long usageId) {
        return inputUsageRecordMapper.selectUsageRecordById(usageId);
    }

    @Override
    public List<InputUsageRecord> selectUsageRecordList(InputUsageRecord usageRecord) {
        return inputUsageRecordMapper.selectUsageRecordList(usageRecord);
    }

    @Override
    public long countUsageRecordList(InputUsageRecord usageRecord) {
        return inputUsageRecordMapper.countUsageRecordList(usageRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertUsageRecord(InputUsageRecord usageRecord) {
        validateUsageRecord(usageRecord);
        if (usageRecord.getUsageTime() == null) {
            usageRecord.setUsageTime(new Date());
        }
        decreaseInventory(usageRecord.getInventoryId(), usageRecord.getUsageQuantity(), "库存不足");
        return inputUsageRecordMapper.insertUsageRecord(usageRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateUsageRecord(InputUsageRecord usageRecord) {
        if (usageRecord == null || usageRecord.getUsageId() == null) {
            throw new IllegalArgumentException("使用记录ID不能为空");
        }
        validateUsageRecord(usageRecord);
        if (usageRecord.getUsageTime() == null) {
            usageRecord.setUsageTime(new Date());
        }
        InputUsageRecord original = requireUsageRecord(usageRecord.getUsageId());
        increaseInventory(original.getInventoryId(), original.getUsageQuantity());
        decreaseInventory(usageRecord.getInventoryId(), usageRecord.getUsageQuantity(), "库存不足，无法完成修改");
        return inputUsageRecordMapper.updateUsageRecord(usageRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteUsageRecordById(Long usageId) {
        InputUsageRecord original = requireUsageRecord(usageId);
        increaseInventory(original.getInventoryId(), original.getUsageQuantity());
        return inputUsageRecordMapper.deleteUsageRecordById(usageId);
    }

    private void validateUsageRecord(InputUsageRecord usageRecord) {
        if (usageRecord == null) {
            throw new IllegalArgumentException("使用记录不能为空");
        }
        if (usageRecord.getInventoryId() == null) {
            throw new IllegalArgumentException("投入品库存不能为空");
        }
        if (usageRecord.getPlotId() == null) {
            throw new IllegalArgumentException("地块不能为空");
        }
        if (usageRecord.getCropId() == null) {
            throw new IllegalArgumentException("作物不能为空");
        }
        if (usageRecord.getPlanId() == null) {
            throw new IllegalArgumentException("种植计划不能为空");
        }
        if (usageRecord.getTaskId() == null) {
            throw new IllegalArgumentException("关联任务不能为空");
        }
        if (usageRecord.getUsageQuantity() == null || usageRecord.getUsageQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("使用数量必须大于0");
        }
    }

    private InputUsageRecord requireUsageRecord(Long usageId) {
        InputUsageRecord usageRecord = inputUsageRecordMapper.selectUsageRecordById(usageId);
        if (usageRecord == null) {
            throw new IllegalArgumentException("使用记录不存在");
        }
        return usageRecord;
    }

    private void increaseInventory(Long inventoryId, BigDecimal quantity) {
        requireInventory(inventoryId);
        int updated = inputInventoryMapper.increaseInventoryQuantity(inventoryId, quantity);
        if (updated <= 0) {
            throw new IllegalArgumentException("库存回滚失败，请稍后重试");
        }
    }

    private void decreaseInventory(Long inventoryId, BigDecimal quantity, String errorMessage) {
        InputInventory inventory = requireInventory(inventoryId);
        BigDecimal currentQuantity = inventory.getQuantity() == null ? BigDecimal.ZERO : inventory.getQuantity();
        if (currentQuantity.compareTo(quantity) < 0) {
            throw new IllegalArgumentException(errorMessage);
        }
        int updated = inputInventoryMapper.decreaseInventoryQuantity(inventoryId, quantity);
        if (updated <= 0) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private InputInventory requireInventory(Long inventoryId) {
        if (inventoryId == null) {
            throw new IllegalArgumentException("投入品库存不能为空");
        }
        InputInventory inventory = inputInventoryMapper.selectInventoryById(inventoryId);
        if (inventory == null) {
            throw new IllegalArgumentException("投入品库存不存在");
        }
        return inventory;
    }
}
