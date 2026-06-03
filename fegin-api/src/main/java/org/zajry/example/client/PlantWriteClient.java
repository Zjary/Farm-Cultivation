package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.Map;

/**
 * Agent 写操作：创建种植计划
 */
@FeignClient(name = "farm-cultivation-plant", contextId = "plantWriteClient", path = "/plant")
public interface PlantWriteClient {

    /** 创建种植计划 */
    @PostMapping("/plan")
    Result<Integer> addPlan(@RequestBody Map<String, Object> planData);
}
