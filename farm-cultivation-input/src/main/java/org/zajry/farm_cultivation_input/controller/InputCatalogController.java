package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_input.domain.InputCatalog;
import org.zajry.farm_cultivation_input.service.IInputCatalogService;
import java.util.List;

/**
 * 投入品目录Controller
 */
@RestController
@RequestMapping("/catalog")
public class InputCatalogController {
    @Autowired
    private IInputCatalogService inputCatalogService;

    @GetMapping("/list")
    public Result<List<InputCatalog>> list(InputCatalog catalog) {
        return Result.success(inputCatalogService.selectCatalogList(catalog));
    }

    @GetMapping("/{catalogId}")
    public Result<InputCatalog> getInfo(@PathVariable("catalogId") Long catalogId) {
        return Result.success(inputCatalogService.selectCatalogById(catalogId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody InputCatalog catalog) {
        return Result.success(inputCatalogService.insertCatalog(catalog));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody InputCatalog catalog) {
        return Result.success(inputCatalogService.updateCatalog(catalog));
    }

    @DeleteMapping("/{catalogId}")
    public Result<Integer> remove(@PathVariable("catalogId") Long catalogId) {
        return Result.success(inputCatalogService.deleteCatalogById(catalogId));
    }
}
