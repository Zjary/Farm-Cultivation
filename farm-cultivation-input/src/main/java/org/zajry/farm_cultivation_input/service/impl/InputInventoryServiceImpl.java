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
        return inputInventoryMapper.selectInventoryById(inventoryId);
    }

    @Override
    public List<InputInventory> selectInventoryList(InputInventory inventory) {
        return inputInventoryMapper.selectInventoryList(inventory);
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
        stockRecord.setType("0"); // 入库
        InputInventory inventory = inputInventoryMapper.selectInventoryById(stockRecord.getInventoryId());
        if (inventory != null) {
            inventory.setQuantity(inventory.getQuantity().add(stockRecord.getQuantity()));
            inputInventoryMapper.updateInventory(inventory);
        }
        return inputStockRecordMapper.insertStockRecord(stockRecord);
    }

    @Override
    @Transactional
    public int stockOut(InputStockRecord stockRecord) {
        stockRecord.setType("1"); // 出库
        InputInventory inventory = inputInventoryMapper.selectInventoryById(stockRecord.getInventoryId());
        if (inventory != null) {
            if (inventory.getQuantity().compareTo(stockRecord.getQuantity()) < 0) {
                throw new RuntimeException("库存不足");
            }
            inventory.setQuantity(inventory.getQuantity().subtract(stockRecord.getQuantity()));
            inputInventoryMapper.updateInventory(inventory);
        }
        return inputStockRecordMapper.insertStockRecord(stockRecord);
    }
}
