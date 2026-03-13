package org.zajry.farm_cultivation_input.service;

import org.zajry.farm_cultivation_input.domain.InputSupplier;
import java.util.List;

/**
 * 供应商Service接口
 */
public interface IInputSupplierService {
    InputSupplier selectSupplierById(Long supplierId);
    List<InputSupplier> selectSupplierList(InputSupplier supplier);
    int insertSupplier(InputSupplier supplier);
    int updateSupplier(InputSupplier supplier);
    int deleteSupplierById(Long supplierId);
}
