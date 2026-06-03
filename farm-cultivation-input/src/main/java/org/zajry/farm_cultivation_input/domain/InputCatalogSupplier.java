package org.zajry.farm_cultivation_input.domain;

import lombok.Data;

/**
 * 投入品目录供应商关联对象 catalog_supplier
 */
@Data
public class InputCatalogSupplier {
    private Long catalogId;
    private Long supplierId;
}
