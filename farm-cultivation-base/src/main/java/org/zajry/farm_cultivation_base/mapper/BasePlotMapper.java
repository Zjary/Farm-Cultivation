package org.zajry.farm_cultivation_base.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_common.domain.base.BasePlot;
import java.util.List;

/**
 * 地块信息Mapper接口
 */
@Mapper
public interface BasePlotMapper {
    /**
     * 查询地块信息
     */
    BasePlot selectBasePlotById(Long plotId);

    /**
     * 查询地块信息列表
     */
    List<BasePlot> selectBasePlotList(BasePlot basePlot);
    long countBasePlotList(BasePlot basePlot);

    /**
     * 新增地块信息
     */
    int insertBasePlot(BasePlot basePlot);

    /**
     * 修改地块信息
     */
    int updateBasePlot(BasePlot basePlot);

    /**
     * 删除地块信息
     */
    int deleteBasePlotById(Long plotId);
}
