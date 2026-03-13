package org.zajry.farm_cultivation_input.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_input.domain.InputSupplier;
import java.util.List;

/**
 * 供应商Mapper接口
 */
@Mapper
public interface InputSupplierMapper {
    InputSupplier selectSupplierById(Long supplierId);
    List<InputSupplier> selectSupplierList(InputSupplier supplier);
    int insertSupplier(InputSupplier supplier);
    int updateSupplier(InputSupplier supplier);
    int deleteSupplierById(Long supplierId);
}
