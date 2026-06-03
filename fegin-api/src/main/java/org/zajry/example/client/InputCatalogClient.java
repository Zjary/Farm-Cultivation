package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.List;
import java.util.Map;

@FeignClient(name = "farm-cultivation-input", contextId = "inputCatalogClient", path = "/input")
public interface InputCatalogClient {

    @GetMapping("/catalog/list")
    Result<List<Map<String, Object>>> list(@RequestParam(value = "categoryId", required = false) Long categoryId);

    @GetMapping("/catalog/{catalogId}")
    Result<Map<String, Object>> getInfo(@PathVariable("catalogId") Long catalogId);
}
