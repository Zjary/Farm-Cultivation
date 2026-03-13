package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_input.domain.InputCategory;
import org.zajry.farm_cultivation_input.service.IInputCategoryService;
import java.util.List;

/**
 * 投入品分类Controller
 */
@RestController
@RequestMapping("/category")
public class InputCategoryController {
    @Autowired
    private IInputCategoryService inputCategoryService;

    @GetMapping("/list")
    public Result<List<InputCategory>> list(InputCategory category) {
        return Result.success(inputCategoryService.selectCategoryList(category));
    }

    @GetMapping("/{categoryId}")
    public Result<InputCategory> getInfo(@PathVariable("categoryId") Long categoryId) {
        return Result.success(inputCategoryService.selectCategoryById(categoryId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody InputCategory category) {
        return Result.success(inputCategoryService.insertCategory(category));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody InputCategory category) {
        return Result.success(inputCategoryService.updateCategory(category));
    }

    @DeleteMapping("/{categoryId}")
    public Result<Integer> remove(@PathVariable("categoryId") Long categoryId) {
        return Result.success(inputCategoryService.deleteCategoryById(categoryId));
    }
}
