package org.zajry.farm_cultivation_input.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_input.domain.InputCatalog;
import org.zajry.farm_cultivation_input.mapper.InputCatalogMapper;
import org.zajry.farm_cultivation_input.service.IInputCatalogService;
import java.util.List;

/**
 * 投入品目录Service业务层处理
 */
@Service
public class InputCatalogServiceImpl implements IInputCatalogService {
    @Autowired
    private InputCatalogMapper inputCatalogMapper;

    @Override
    public InputCatalog selectCatalogById(Long catalogId) {
        return inputCatalogMapper.selectCatalogById(catalogId);
    }

    @Override
    public List<InputCatalog> selectCatalogList(InputCatalog catalog) {
        return inputCatalogMapper.selectCatalogList(catalog);
    }

    @Override
    public int insertCatalog(InputCatalog catalog) {
        return inputCatalogMapper.insertCatalog(catalog);
    }

    @Override
    public int updateCatalog(InputCatalog catalog) {
        return inputCatalogMapper.updateCatalog(catalog);
    }

    @Override
    public int deleteCatalogById(Long catalogId) {
        return inputCatalogMapper.deleteCatalogById(catalogId);
    }
}
