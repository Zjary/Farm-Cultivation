package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_input.domain.InputProductForm;
import org.zajry.farm_cultivation_input.domain.InputProductView;
import org.zajry.farm_cultivation_input.service.IInputProductService;

/**
 * 投入品一站式录入Controller
 */
@RestController
@RequestMapping("/product")
public class InputProductController {

    @Autowired
    private IInputProductService inputProductService;

    /**
     * 查询投入品详情（含供应商和库存）
     */
    @GetMapping("/{catalogId}")
    public Result<InputProductView> getInfo(@PathVariable("catalogId") Long catalogId) {
        return Result.success(inputProductService.getProduct(catalogId));
    }

    /**
     * 一站式创建投入品
     */
    @PostMapping
    public Result<InputProductView> add(@RequestBody InputProductForm form) {
        return Result.success(inputProductService.createProduct(form));
    }

    /**
     * 一站式更新投入品
     */
    @PutMapping
    public Result<InputProductView> edit(@RequestBody InputProductForm form) {
        return Result.success(inputProductService.updateProduct(form));
    }
}
