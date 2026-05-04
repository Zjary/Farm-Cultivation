package org.zajry.farm_cultivation_base.service;

import org.zajry.farm_cultivation_common.domain.base.BaseCrop;
import java.util.List;

/**
 * 作物品种Service接口
 */
public interface IBaseCropService {
    BaseCrop selectBaseCropById(Long cropId);
    List<BaseCrop> selectBaseCropList(BaseCrop baseCrop);
    long countBaseCropList(BaseCrop baseCrop);
    int insertBaseCrop(BaseCrop baseCrop);
    int updateBaseCrop(BaseCrop baseCrop);
    int deleteBaseCropById(Long cropId);
}
