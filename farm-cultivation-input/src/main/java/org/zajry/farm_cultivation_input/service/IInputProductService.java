package org.zajry.farm_cultivation_input.service;

import org.zajry.farm_cultivation_input.domain.InputProductForm;
import org.zajry.farm_cultivation_input.domain.InputProductView;

/**
 * 投入品一站式聚合服务
 */
public interface IInputProductService {

    /**
     * 一站式创建投入品：目录 + 供应商关联 + 可选首次入库
     */
    InputProductView createProduct(InputProductForm form);

    /**
     * 查询投入品详情：目录 + 关联供应商 + 最近库存
     */
    InputProductView getProduct(Long catalogId);

    /**
     * 一站式更新投入品：更新目录 + 替换供应商关联
     */
    InputProductView updateProduct(InputProductForm form);
}
