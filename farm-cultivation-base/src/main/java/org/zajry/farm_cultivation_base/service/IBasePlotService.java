package org.zajry.farm_cultivation_base.service;

import org.zajry.farm_cultivation_common.domain.base.BasePlot;
import java.util.List;

/**
 * 地块信息Service接口
 */
public interface IBasePlotService {
    BasePlot selectBasePlotById(Long plotId);
    List<BasePlot> selectBasePlotList(BasePlot basePlot);
    long countBasePlotList(BasePlot basePlot);
    int insertBasePlot(BasePlot basePlot);
    int updateBasePlot(BasePlot basePlot);
    int deleteBasePlotById(Long plotId);
    int updatePlotStatus(Long plotId, String status);
}
