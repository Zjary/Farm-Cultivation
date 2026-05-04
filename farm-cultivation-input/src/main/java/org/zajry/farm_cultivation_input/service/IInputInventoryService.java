package org.zajry.farm_cultivation_input.service;

import org.zajry.farm_cultivation_input.domain.InputInventory;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import java.util.List;

/**
 * 投入品库存Service接口
 */
public interface IInputInventoryService {
    InputInventory selectInventoryById(Long inventoryId);
    List<InputInventory> selectInventoryList(InputInventory inventory);
    long countInventoryList(InputInventory inventory);
    int insertInventory(InputInventory inventory);
    int updateInventory(InputInventory inventory);
    int deleteInventoryById(Long inventoryId);

    /**
     * 入库操作
     */
    int stockIn(InputStockRecord stockRecord);

    /**
     * 出库操作
     */
    int stockOut(InputStockRecord stockRecord);
}
