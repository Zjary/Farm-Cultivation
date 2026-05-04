package org.zajry.farm_cultivation_user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_user.domain.PersonForm;
import org.zajry.farm_cultivation_user.domain.PersonView;
import org.zajry.farm_cultivation_user.service.IPersonService;

import java.util.List;

/**
 * 人员统一维护Controller。
 */
@RestController
@RequestMapping("/person")
public class PersonController {

    @Autowired
    private IPersonService personService;

    @GetMapping("/list")
    public Result<List<PersonView>> list(PersonForm query) {
        return Result.success(personService.selectPersonList(query));
    }

    @GetMapping("/{personId}")
    public Result<PersonView> getInfo(@PathVariable("personId") Long personId) {
        return Result.success(personService.selectPersonById(personId));
    }

    @PostMapping("/add")
    public Result<PersonView> add(@RequestBody PersonForm form) {
        return Result.success(personService.insertPerson(form));
    }

    @PutMapping("/edit")
    public Result<PersonView> edit(@RequestBody PersonForm form) {
        return Result.success(personService.updatePerson(form));
    }

    @DeleteMapping("/{personId}")
    public Result<Integer> remove(@PathVariable("personId") Long personId) {
        return Result.success(personService.deletePersonById(personId));
    }
}
