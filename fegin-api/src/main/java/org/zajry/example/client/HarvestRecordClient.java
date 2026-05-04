package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.zajry.farm_cultivation_common.domain.Result;

import java.util.List;
import java.util.Map;

@FeignClient(name = "farm-cultivation-plant", contextId = "harvestRecordClient", path = "/plant")
public interface HarvestRecordClient {
    @GetMapping("/harvest/plan/{planId}")
    Result<List<Map<String, Object>>> listByPlan(@PathVariable("planId") Long planId,
                                                 @RequestParam(value = "status", required = false) String status);
}
