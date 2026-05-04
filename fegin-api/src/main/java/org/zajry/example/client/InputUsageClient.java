package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.input.InputUsageRecord;
import java.util.List;

@FeignClient(name = "farm-cultivation-input", contextId = "inputUsageClient", path = "/input")
public interface InputUsageClient {
    @GetMapping("/usage/plan/{planId}")
    Result<List<InputUsageRecord>> list(@PathVariable("planId") Long planId);
}
