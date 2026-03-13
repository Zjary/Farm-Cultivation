package org.zajry.farm_cultivation_input.service;

import org.zajry.farm_cultivation_input.domain.InputCatalog;
import java.util.List;

/**
 * 投入品目录Service接口
 */
public interface IInputCatalogService {
    InputCatalog selectCatalogById(Long catalogId);
    List<InputCatalog> selectCatalogList(InputCatalog catalog);
    int insertCatalog(InputCatalog catalog);
    int updateCatalog(InputCatalog catalog);
    int deleteCatalogById(Long catalogId);
}
