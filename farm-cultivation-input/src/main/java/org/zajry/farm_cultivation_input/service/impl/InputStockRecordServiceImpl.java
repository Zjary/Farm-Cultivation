package org.zajry.farm_cultivation_input.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import org.zajry.farm_cultivation_input.domain.InputInventory;
import org.zajry.farm_cultivation_input.mapper.InputInventoryMapper;
import org.zajry.farm_cultivation_input.mapper.InputStockRecordMapper;
import org.zajry.farm_cultivation_input.service.IInputStockRecordService;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存流水Service业务层处理
 */
@Service
public class InputStockRecordServiceImpl implements IInputStockRecordService {
    @Autowired
    private InputStockRecordMapper inputStockRecordMapper;

    @Autowired
    private InputInventoryMapper inputInventoryMapper;

    @Override
    public InputStockRecord selectStockRecordById(Long recordId) {
        return inputStockRecordMapper.selectStockRecordById(recordId);
    }

    @Override
    public List<InputStockRecord> selectStockRecordList(InputStockRecord stockRecord) {
        return inputStockRecordMapper.selectStockRecordList(stockRecord);
    }

    @Override
    public long countStockRecordList(InputStockRecord stockRecord) {
        return inputStockRecordMapper.countStockRecordList(stockRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertStockRecord(InputStockRecord stockRecord) {
        validateStockRecord(stockRecord);
        applyInventoryEffect(stockRecord);
        return inputStockRecordMapper.insertStockRecord(stockRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStockRecord(InputStockRecord stockRecord) {
        if (stockRecord == null || stockRecord.getRecordId() == null) {
            throw new IllegalArgumentException("库存流水ID不能为空");
        }
        validateStockRecord(stockRecord);
        InputStockRecord original = requireStockRecord(stockRecord.getRecordId());
        rollbackInventoryEffect(original);
        applyInventoryEffect(stockRecord);
        return inputStockRecordMapper.updateStockRecord(stockRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteStockRecordById(Long recordId) {
        InputStockRecord original = requireStockRecord(recordId);
        rollbackInventoryEffect(original);
        return inputStockRecordMapper.deleteStockRecordById(recordId);
    }

    private InputStockRecord requireStockRecord(Long recordId) {
        InputStockRecord record = inputStockRecordMapper.selectStockRecordById(recordId);
        if (record == null) {
            throw new IllegalArgumentException("库存流水不存在");
        }
        return record;
    }

    private void rollbackInventoryEffect(InputStockRecord stockRecord) {
        if ("1".equals(stockRecord.getType())) {
            changeInventoryQuantity(stockRecord.getInventoryId(), stockRecord.getQuantity(), true, "原出库记录回滚失败");
            return;
        }
        changeInventoryQuantity(stockRecord.getInventoryId(), stockRecord.getQuantity(), false, "原入库记录回滚失败");
    }

    private void applyInventoryEffect(InputStockRecord stockRecord) {
        if ("1".equals(stockRecord.getType())) {
            changeInventoryQuantity(stockRecord.getInventoryId(), stockRecord.getQuantity(), false, "库存不足，无法完成修改");
            return;
        }
        changeInventoryQuantity(stockRecord.getInventoryId(), stockRecord.getQuantity(), true, "库存回补失败，请稍后重试");
    }

    private void changeInventoryQuantity(Long inventoryId, BigDecimal quantity, boolean increase, String errorMessage) {
        InputInventory inventory = requireInventory(inventoryId);
        if (!increase) {
            BigDecimal current = inventory.getQuantity() == null ? BigDecimal.ZERO : inventory.getQuantity();
            if (current.compareTo(quantity) < 0) {
                throw new IllegalArgumentException(errorMessage);
            }
        }
        int updated = increase
                ? inputInventoryMapper.increaseInventoryQuantity(inventoryId, quantity)
                : inputInventoryMapper.decreaseInventoryQuantity(inventoryId, quantity);
        if (updated <= 0) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private InputInventory requireInventory(Long inventoryId) {
        if (inventoryId == null) {
            throw new IllegalArgumentException("库存ID不能为空");
        }
        InputInventory inventory = inputInventoryMapper.selectInventoryById(inventoryId);
        if (inventory == null) {
            throw new IllegalArgumentException("库存记录不存在");
        }
        return inventory;
    }

    private void validateStockRecord(InputStockRecord stockRecord) {
        if (stockRecord.getInventoryId() == null) {
            throw new IllegalArgumentException("库存ID不能为空");
        }
        if (stockRecord.getType() == null || (!"0".equals(stockRecord.getType()) && !"1".equals(stockRecord.getType()))) {
            throw new IllegalArgumentException("流水类型仅支持入库或出库");
        }
        if (stockRecord.getQuantity() == null || stockRecord.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("数量必须大于0");
        }
    }
}
