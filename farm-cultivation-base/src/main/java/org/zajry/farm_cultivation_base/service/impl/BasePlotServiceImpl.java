package org.zajry.farm_cultivation_base.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_common.domain.base.BasePlot;
import org.zajry.farm_cultivation_base.mapper.BasePlotMapper;
import org.zajry.farm_cultivation_base.service.IBasePlotService;
import java.util.Date;
import java.util.List;

/**
 * 地块信息Service业务层处理
 */
@Service
public class BasePlotServiceImpl implements IBasePlotService {
    @Autowired
    private BasePlotMapper basePlotMapper;

    @Override
    @Cacheable(value = "plot", key = "#plotId")
    public BasePlot selectBasePlotById(Long plotId) {
        return basePlotMapper.selectBasePlotById(plotId);
    }

    @Override
    public List<BasePlot> selectBasePlotList(BasePlot basePlot) {
        return basePlotMapper.selectBasePlotList(basePlot);
    }

    @Override
    public long countBasePlotList(BasePlot basePlot) {
        return basePlotMapper.countBasePlotList(basePlot);
    }

    @Override
    public int insertBasePlot(BasePlot basePlot) {
        if (basePlot.getStatus() == null || basePlot.getStatus().isBlank()) {
            basePlot.setStatus("0");
        }
        basePlot.setCreateTime(new Date());
        return basePlotMapper.insertBasePlot(basePlot);
    }

    @Override
    @CacheEvict(value = "plot", key = "#basePlot.plotId")
    public int updateBasePlot(BasePlot basePlot) {
        basePlot.setUpdateTime(new Date());
        return basePlotMapper.updateBasePlot(basePlot);
    }

    @Override
    @CacheEvict(value = "plot", key = "#plotId")
    public int deleteBasePlotById(Long plotId) {
        return basePlotMapper.deleteBasePlotById(plotId);
    }

    @Override
    @CacheEvict(value = "plot", key = "#plotId")
    public int updatePlotStatus(Long plotId, String status) {
        BasePlot plot = new BasePlot();
        plot.setPlotId(plotId);
        plot.setStatus(status);
        plot.setUpdateTime(new Date());
        return basePlotMapper.updateBasePlot(plot);
    }
}
