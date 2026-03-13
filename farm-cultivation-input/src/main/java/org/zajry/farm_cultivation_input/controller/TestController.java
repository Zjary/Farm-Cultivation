package org.zajry.farm_cultivation_input.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController()
@RequestMapping("/v1")
public class TestController {
    @PostMapping("/get")
    public String get() {
        return "order";
    }
}
