package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.base.BaseCrop;

import java.util.List;
import java.util.Map;

@FeignClient(name = "farm-cultivation-base", contextId = "baseCropClient", path = "/base")
public interface BaseCropClient {
    @GetMapping("/crop/{cropId}")
    Result<BaseCrop> getInfo(@PathVariable("cropId") Long cropId);

    @GetMapping("/crop/list")
    Result<Map<String, Object>> listAll();
}
