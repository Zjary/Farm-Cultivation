package org.zajry.farm_cultivation_input.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_input.domain.InputInventory;
import java.util.List;

/**
 * 投入品库存Mapper接口
 */
@Mapper
public interface InputInventoryMapper {
    InputInventory selectInventoryById(Long inventoryId);
    List<InputInventory> selectInventoryList(InputInventory inventory);
    int insertInventory(InputInventory inventory);
    int updateInventory(InputInventory inventory);
    int deleteInventoryById(Long inventoryId);
}
