package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.base.BasePlot;

import java.util.Map;

@FeignClient(name = "farm-cultivation-base", contextId = "basePlotClient", path = "/base")
public interface BasePlotClient {
    @GetMapping("/plot/{plotId}")
    Result<BasePlot> getInfo(@PathVariable("plotId") Long plotId);

    @GetMapping("/plot/list")
    Result<Map<String, Object>> listAll(@RequestParam(value = "status", required = false) String status);

    @PutMapping("/plot/status")
    Result<Integer> updateStatus(@RequestBody BasePlot basePlot);
}
