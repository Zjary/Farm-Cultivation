package org.zajry.farm_cultivation_input.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_input.domain.InputSupplier;
import org.zajry.farm_cultivation_input.mapper.InputSupplierMapper;
import org.zajry.farm_cultivation_input.service.IInputSupplierService;
import java.util.List;

/**
 * 供应商Service业务层处理
 */
@Service
public class InputSupplierServiceImpl implements IInputSupplierService {
    @Autowired
    private InputSupplierMapper inputSupplierMapper;

    @Override
    public InputSupplier selectSupplierById(Long supplierId) {
        return inputSupplierMapper.selectSupplierById(supplierId);
    }

    @Override
    public List<InputSupplier> selectSupplierList(InputSupplier supplier) {
        return inputSupplierMapper.selectSupplierList(supplier);
    }

    @Override
    public int insertSupplier(InputSupplier supplier) {
        return inputSupplierMapper.insertSupplier(supplier);
    }

    @Override
    public int updateSupplier(InputSupplier supplier) {
        return inputSupplierMapper.updateSupplier(supplier);
    }

    @Override
    public int deleteSupplierById(Long supplierId) {
        return inputSupplierMapper.deleteSupplierById(supplierId);
    }
}
