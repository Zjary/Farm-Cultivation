package org.zajry.farm_cultivation_input.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.zajry.farm_cultivation_input.domain.InputCatalog;
import org.zajry.farm_cultivation_input.domain.InputCatalogSupplier;
import org.zajry.farm_cultivation_input.domain.InputInventory;
import org.zajry.farm_cultivation_input.domain.InputProductForm;
import org.zajry.farm_cultivation_input.domain.InputProductView;
import org.zajry.farm_cultivation_input.domain.InputStockRecord;
import org.zajry.farm_cultivation_input.domain.InputSupplier;
import org.zajry.farm_cultivation_input.mapper.InputCatalogMapper;
import org.zajry.farm_cultivation_input.mapper.InputCatalogSupplierMapper;
import org.zajry.farm_cultivation_input.mapper.InputCategoryMapper;
import org.zajry.farm_cultivation_input.mapper.InputInventoryMapper;
import org.zajry.farm_cultivation_input.mapper.InputStockRecordMapper;
import org.zajry.farm_cultivation_input.mapper.InputSupplierMapper;
import org.zajry.farm_cultivation_input.service.IInputProductService;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 投入品一站式聚合服务实现
 */
@Service
public class InputProductServiceImpl implements IInputProductService {

    @Autowired
    private InputCatalogMapper inputCatalogMapper;

    @Autowired
    private InputCatalogSupplierMapper inputCatalogSupplierMapper;

    @Autowired
    private InputSupplierMapper inputSupplierMapper;

    @Autowired
    private InputCategoryMapper inputCategoryMapper;

    @Autowired
    private InputInventoryMapper inputInventoryMapper;

    @Autowired
    private InputStockRecordMapper inputStockRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InputProductView createProduct(InputProductForm form) {
        validateCreateForm(form);

        // 1. 插入投入品目录
        InputCatalog catalog = buildCatalog(form);
        inputCatalogMapper.insertCatalog(catalog);

        // 2. 批量插入供应商关联
        List<Long> supplierIds = deduplicate(form.getSupplierIds());
        insertCatalogSuppliers(catalog.getCatalogId(), supplierIds);

        // 3. 可选：首次入库
        if (StringUtils.hasText(form.getBatchNo())) {
            doFirstStockIn(catalog.getCatalogId(), supplierIds, form);
        }

        // 4. 组装返回
        return assembleView(catalog.getCatalogId());
    }

    @Override
    public InputProductView getProduct(Long catalogId) {
        if (catalogId == null) {
            throw new IllegalArgumentException("目录ID不能为空");
        }
        InputCatalog catalog = inputCatalogMapper.selectCatalogById(catalogId);
        if (catalog == null) {
            throw new IllegalArgumentException("投入品目录不存在");
        }
        return assembleView(catalogId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InputProductView updateProduct(InputProductForm form) {
        if (form.getCatalogId() == null) {
            throw new IllegalArgumentException("目录ID不能为空");
        }

        // 1. 更新目录
        InputCatalog catalog = buildCatalog(form);
        catalog.setCatalogId(form.getCatalogId());
        inputCatalogMapper.updateCatalog(catalog);

        // 2. 替换供应商关联
        if (!CollectionUtils.isEmpty(form.getSupplierIds())) {
            List<Long> supplierIds = deduplicate(form.getSupplierIds());
            inputCatalogSupplierMapper.deleteByCatalogId(form.getCatalogId());
            insertCatalogSuppliers(form.getCatalogId(), supplierIds);
        }

        return assembleView(form.getCatalogId());
    }

    // ==================== 私有方法 ====================

    private void validateCreateForm(InputProductForm form) {
        if (form == null) {
            throw new IllegalArgumentException("表单不能为空");
        }
        if (!StringUtils.hasText(form.getCatalogName())) {
            throw new IllegalArgumentException("投入品名称不能为空");
        }
        if (form.getCategoryId() == null) {
            throw new IllegalArgumentException("所属分类不能为空");
        }
        if (CollectionUtils.isEmpty(form.getSupplierIds())) {
            throw new IllegalArgumentException("至少选择一个供应商");
        }
    }

    private InputCatalog buildCatalog(InputProductForm form) {
        InputCatalog catalog = new InputCatalog();
        catalog.setCatalogName(form.getCatalogName());
        catalog.setCategoryId(form.getCategoryId());
        catalog.setSpec(form.getSpec());
        catalog.setUnit(form.getUnit());
        catalog.setManufacturer(form.getManufacturer());
        catalog.setShelfLife(form.getShelfLife());
        catalog.setSafetyStandard(form.getSafetyStandard());
        catalog.setStatus(StringUtils.hasText(form.getStatus()) ? form.getStatus() : "0");
        catalog.setRemark(form.getRemark());
        return catalog;
    }

    private List<Long> deduplicate(List<Long> supplierIds) {
        return new ArrayList<>(new LinkedHashSet<>(supplierIds));
    }

    private void insertCatalogSuppliers(Long catalogId, List<Long> supplierIds) {
        List<InputCatalogSupplier> list = new ArrayList<>();
        for (Long supplierId : supplierIds) {
            InputCatalogSupplier cs = new InputCatalogSupplier();
            cs.setCatalogId(catalogId);
            cs.setSupplierId(supplierId);
            list.add(cs);
        }
        inputCatalogSupplierMapper.insertBatch(list);
    }

    private void doFirstStockIn(Long catalogId, List<Long> supplierIds, InputProductForm form) {
        // 入库时取供应商列表的第一个作为默认供应商
        Long stockSupplierId = supplierIds.get(0);

        InputInventory inventory = new InputInventory();
        inventory.setCatalogId(catalogId);
        inventory.setSupplierId(stockSupplierId);
        inventory.setBatchNo(form.getBatchNo());
        inventory.setQuantity(form.getQuantity() != null ? form.getQuantity() : java.math.BigDecimal.ZERO);
        inventory.setUnitPrice(form.getUnitPrice());
        inventory.setExpiryDate(form.getExpiryDate());
        inventory.setMinStock(form.getMinStock());
        inputInventoryMapper.insertInventory(inventory);

        // 写入库流水
        InputStockRecord record = new InputStockRecord();
        record.setInventoryId(inventory.getInventoryId());
        record.setType("0");
        record.setQuantity(inventory.getQuantity());
        record.setPurpose("首次入库");
        inputStockRecordMapper.insertStockRecord(record);
    }

    private InputProductView assembleView(Long catalogId) {
        InputCatalog catalog = inputCatalogMapper.selectCatalogById(catalogId);

        InputProductView view = new InputProductView();
        // 复制目录字段
        view.setCatalogId(catalog.getCatalogId());
        view.setCatalogName(catalog.getCatalogName());
        view.setCategoryId(catalog.getCategoryId());
        view.setCategoryName(catalog.getCategoryName());
        view.setSpec(catalog.getSpec());
        view.setUnit(catalog.getUnit());
        view.setManufacturer(catalog.getManufacturer());
        view.setShelfLife(catalog.getShelfLife());
        view.setSafetyStandard(catalog.getSafetyStandard());
        view.setStatus(catalog.getStatus());
        view.setCreateBy(catalog.getCreateBy());
        view.setCreateTime(catalog.getCreateTime());
        view.setUpdateBy(catalog.getUpdateBy());
        view.setUpdateTime(catalog.getUpdateTime());
        view.setRemark(catalog.getRemark());

        // 查询关联供应商
        List<Long> supplierIds = inputCatalogSupplierMapper.selectSupplierIdsByCatalogId(catalogId);
        List<InputSupplier> suppliers = new ArrayList<>();
        for (Long supplierId : supplierIds) {
            InputSupplier supplier = inputSupplierMapper.selectSupplierById(supplierId);
            if (supplier != null) {
                suppliers.add(supplier);
            }
        }
        view.setSuppliers(suppliers);

        // 查询该目录下的库存列表
        InputInventory query = new InputInventory();
        query.setCatalogId(catalogId);
        List<InputInventory> inventories = inputInventoryMapper.selectInventoryList(query);
        view.setInventories(inventories);

        return view;
    }
}
