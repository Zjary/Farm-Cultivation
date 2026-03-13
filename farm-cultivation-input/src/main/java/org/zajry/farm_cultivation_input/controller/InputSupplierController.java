package org.zajry.farm_cultivation_input.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_input.domain.InputSupplier;
import org.zajry.farm_cultivation_input.service.IInputSupplierService;
import java.util.List;

/**
 * 供应商Controller
 */
@RestController
@RequestMapping("/supplier")
public class InputSupplierController {
    @Autowired
    private IInputSupplierService inputSupplierService;

    @GetMapping("/list")
    public Result<List<InputSupplier>> list(InputSupplier supplier) {
        return Result.success(inputSupplierService.selectSupplierList(supplier));
    }

    @GetMapping("/{supplierId}")
    public Result<InputSupplier> getInfo(@PathVariable("supplierId") Long supplierId) {
        return Result.success(inputSupplierService.selectSupplierById(supplierId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody InputSupplier supplier) {
        return Result.success(inputSupplierService.insertSupplier(supplier));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody InputSupplier supplier) {
        return Result.success(inputSupplierService.updateSupplier(supplier));
    }

    @DeleteMapping("/{supplierId}")
    public Result<Integer> remove(@PathVariable("supplierId") Long supplierId) {
        return Result.success(inputSupplierService.deleteSupplierById(supplierId));
    }
}
