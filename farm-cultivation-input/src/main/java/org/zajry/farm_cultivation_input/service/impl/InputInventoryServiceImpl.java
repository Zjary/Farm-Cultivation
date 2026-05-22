package org.zajry.farm_cultivation_input.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zajry.farm_cultivation_input.domain.InputInventory;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import org.zajry.farm_cultivation_input.mapper.InputInventoryMapper;
import org.zajry.farm_cultivation_input.mapper.InputStockRecordMapper;
import org.zajry.farm_cultivation_input.service.IInputInventoryService;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 投入品库存Service业务层处理
 */
@Service
public class InputInventoryServiceImpl implements IInputInventoryService {
    @Autowired
    private InputInventoryMapper inputInventoryMapper;

    @Autowired
    private InputStockRecordMapper inputStockRecordMapper;

    @Override
    public InputInventory selectInventoryById(Long inventoryId) {
        InputInventory inventory = inputInventoryMapper.selectInventoryById(inventoryId);
        if (inventory != null) {
            checkStatus(inventory);
        }
        return inventory;
    }

    @Override
    public List<InputInventory> selectInventoryList(InputInventory inventory) {
        List<InputInventory> list = inputInventoryMapper.selectInventoryList(inventory);
        for (InputInventory item : list) {
            checkStatus(item);
        }
        return list;
    }

    @Override
    public long countInventoryList(InputInventory inventory) {
        return inputInventoryMapper.countInventoryList(inventory);
    }

    private void checkStatus(InputInventory inventory) {
        if (inventory.getMinStock() != null && inventory.getQuantity() != null) {
            boolean isThresholdSet = inventory.getMinStock().compareTo(BigDecimal.ZERO) > 0;
            inventory.setIsLowStock(isThresholdSet && inventory.getQuantity().compareTo(inventory.getMinStock()) <= 0);
        }
        if (inventory.getExpiryDate() != null) {
            inventory.setIsExpired(inventory.getExpiryDate().before(new Date()));
        }
    }

    @Override
    public int insertInventory(InputInventory inventory) {
        return inputInventoryMapper.insertInventory(inventory);
    }

    @Override
    public int updateInventory(InputInventory inventory) {
        return inputInventoryMapper.updateInventory(inventory);
    }

    @Override
    public int deleteInventoryById(Long inventoryId) {
        return inputInventoryMapper.deleteInventoryById(inventoryId);
    }

    @Override
    @Transactional
    public int stockIn(InputStockRecord stockRecord) {
        validateStockRecord(stockRecord);
        stockRecord.setType("0"); // 入库
        InputInventory inventory = requireInventory(stockRecord.getInventoryId());
        int updated = inputInventoryMapper.increaseInventoryQuantity(stockRecord.getInventoryId(), stockRecord.getQuantity());
        if (updated <= 0) {
            throw new IllegalArgumentException("库存入库失败，请稍后重试");
        }
        inventory.setQuantity((inventory.getQuantity() == null ? BigDecimal.ZERO : inventory.getQuantity()).add(stockRecord.getQuantity()));
        return inputStockRecordMapper.insertStockRecord(stockRecord);
    }

    @Override
    @Transactional
    public int stockOut(InputStockRecord stockRecord) {
        validateStockRecord(stockRecord);
        stockRecord.setType("1"); // 出库
        InputInventory inventory = requireInventory(stockRecord.getInventoryId());
        BigDecimal currentQuantity = inventory.getQuantity() == null ? BigDecimal.ZERO : inventory.getQuantity();
        if (currentQuantity.compareTo(stockRecord.getQuantity()) < 0) {
            throw new IllegalArgumentException("库存不足");
        }
        int updated = inputInventoryMapper.decreaseInventoryQuantity(stockRecord.getInventoryId(), stockRecord.getQuantity());
        if (updated <= 0) {
            throw new IllegalArgumentException("库存不足或库存已发生变化，请刷新后重试");
        }
        return inputStockRecordMapper.insertStockRecord(stockRecord);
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
        if (stockRecord == null) {
            throw new IllegalArgumentException("库存流水不能为空");
        }
        if (stockRecord.getInventoryId() == null) {
            throw new IllegalArgumentException("库存ID不能为空");
        }
        if (stockRecord.getQuantity() == null || stockRecord.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("数量必须大于0");
        }
    }
}
