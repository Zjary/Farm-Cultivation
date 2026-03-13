package org.zajry.farm_cultivation_base.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_base.domain.BasePlot;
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
    public BasePlot selectBasePlotById(Long plotId) {
        return basePlotMapper.selectBasePlotById(plotId);
    }

    @Override
    public List<BasePlot> selectBasePlotList(BasePlot basePlot) {
        return basePlotMapper.selectBasePlotList(basePlot);
    }

    @Override
    public int insertBasePlot(BasePlot basePlot) {
        basePlot.setCreateTime(new Date());
        return basePlotMapper.insertBasePlot(basePlot);
    }

    @Override
    public int updateBasePlot(BasePlot basePlot) {
        basePlot.setUpdateTime(new Date());
        return basePlotMapper.updateBasePlot(basePlot);
    }

    @Override
    public int deleteBasePlotById(Long plotId) {
        return basePlotMapper.deleteBasePlotById(plotId);
    }
}
