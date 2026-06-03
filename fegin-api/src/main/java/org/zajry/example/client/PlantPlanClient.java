package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import java.util.List;

@FeignClient(name = "farm-cultivation-plant", contextId = "plantPlanClient", path = "/plant")
public interface PlantPlanClient {
    @GetMapping("/plan/{planId}")
    Result<PlantPlan> getInfo(@PathVariable("planId") Long planId);

    @GetMapping("/plan/list")
    Result<List<PlantPlan>> list(@RequestParam("plotId") Long plotId,
                                 @RequestParam(value = "status", required = false) String status);
}
