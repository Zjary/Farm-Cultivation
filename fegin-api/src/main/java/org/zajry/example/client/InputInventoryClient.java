package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.Map;

@FeignClient(name = "farm-cultivation-input", contextId = "inputInventoryClient", path = "/input")
public interface InputInventoryClient {

    @GetMapping("/inventory/list")
    Result<Map<String, Object>> list();

    @GetMapping("/inventory/stats")
    Result<Map<String, Object>> stats();

    @GetMapping("/inventory/{inventoryId}")
    Result<Map<String, Object>> getInfo(@PathVariable("inventoryId") Long inventoryId);
}
