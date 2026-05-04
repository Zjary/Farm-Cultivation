package org.zajry.farm_cultivation_base.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_common.domain.base.BaseCrop;
import java.util.List;

/**
 * 作物品种Mapper接口
 */
@Mapper
public interface BaseCropMapper {
    /**
     * 查询作物品种
     */
    BaseCrop selectBaseCropById(Long cropId);

    /**
     * 查询作物品种列表
     */
    List<BaseCrop> selectBaseCropList(BaseCrop baseCrop);
    long countBaseCropList(BaseCrop baseCrop);

    /**
     * 新增作物品种
     */
    int insertBaseCrop(BaseCrop baseCrop);

    /**
     * 修改作物品种
     */
    int updateBaseCrop(BaseCrop baseCrop);

    /**
     * 删除作物品种
     */
    int deleteBaseCropById(Long cropId);
}
