package org.zajry.farm_cultivation_base.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_common.domain.base.BaseCrop;
import org.zajry.farm_cultivation_base.mapper.BaseCropMapper;
import org.zajry.farm_cultivation_base.service.IBaseCropService;
import java.util.Date;
import java.util.List;

/**
 * 作物品种Service业务层处理
 */
@Service
public class BaseCropServiceImpl implements IBaseCropService {
    @Autowired
    private BaseCropMapper baseCropMapper;

    @Override
    @Cacheable(value = "crop", key = "#cropId")
    public BaseCrop selectBaseCropById(Long cropId) {
        return baseCropMapper.selectBaseCropById(cropId);
    }

    @Override
    public List<BaseCrop> selectBaseCropList(BaseCrop baseCrop) {
        return baseCropMapper.selectBaseCropList(baseCrop);
    }

    @Override
    public long countBaseCropList(BaseCrop baseCrop) {
        return baseCropMapper.countBaseCropList(baseCrop);
    }

    @Override
    public int insertBaseCrop(BaseCrop baseCrop) {
        if (baseCrop.getCropType() == null || baseCrop.getCropType().isBlank()) {
            baseCrop.setCropType("0");
        }
        baseCrop.setCreateTime(new Date());
        return baseCropMapper.insertBaseCrop(baseCrop);
    }

    @Override
    @CacheEvict(value = "crop", key = "#baseCrop.cropId")
    public int updateBaseCrop(BaseCrop baseCrop) {
        baseCrop.setUpdateTime(new Date());
        return baseCropMapper.updateBaseCrop(baseCrop);
    }

    @Override
    @CacheEvict(value = "crop", key = "#cropId")
    public int deleteBaseCropById(Long cropId) {
        return baseCropMapper.deleteBaseCropById(cropId);
    }
}
