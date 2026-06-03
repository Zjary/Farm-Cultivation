package org.zajry.farm_cultivation_input.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_input.domain.InputCatalogSupplier;

import java.util.List;

/**
 * 投入品目录供应商关联 Mapper 接口
 */
@Mapper
public interface InputCatalogSupplierMapper {

    /**
     * 根据目录ID查询关联的供应商ID列表
     */
    List<Long> selectSupplierIdsByCatalogId(Long catalogId);

    /**
     * 新增目录供应商关联
     */
    int insertCatalogSupplier(InputCatalogSupplier record);

    /**
     * 批量新增目录供应商关联
     */
    int insertBatch(List<InputCatalogSupplier> list);

    /**
     * 根据目录ID删除所有供应商关联
     */
    int deleteByCatalogId(Long catalogId);
}
