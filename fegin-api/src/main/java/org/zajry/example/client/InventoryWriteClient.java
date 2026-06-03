package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.Map;

/**
 * Agent 写操作：入库补货
 */
@FeignClient(name = "farm-cultivation-input", contextId = "inventoryWriteClient", path = "/input")
public interface InventoryWriteClient {

    /** 入库/补货 */
    @PostMapping("/inventory/stockIn")
    Result<Integer> stockIn(@RequestBody Map<String, Object> stockRecord);
}
