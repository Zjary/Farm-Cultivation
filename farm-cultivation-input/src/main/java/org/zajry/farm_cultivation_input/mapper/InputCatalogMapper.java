package org.zajry.farm_cultivation_input.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_input.domain.InputCatalog;
import java.util.List;

/**
 * 投入品目录Mapper接口
 */
@Mapper
public interface InputCatalogMapper {
    InputCatalog selectCatalogById(Long catalogId);
    List<InputCatalog> selectCatalogList(InputCatalog catalog);
    int insertCatalog(InputCatalog catalog);
    int updateCatalog(InputCatalog catalog);
    int deleteCatalogById(Long catalogId);
}
