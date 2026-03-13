package org.zajry.farm_cultivation_user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zajry.example.client.orderClient.TestOrderClient;

@RestController()
@RequestMapping("/v1")
public class TestController {
    @Autowired
    private TestOrderClient testOrderClient;

    @PostMapping("/get")
    public String get(){
        return testOrderClient.get();
    }
}
