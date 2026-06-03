package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.zajry.farm_cultivation_common.domain.Result;

import java.util.List;
import java.util.Map;

@FeignClient(name = "farm-cultivation-task", contextId = "taskAnomalyClient", path = "/task")
public interface TaskAnomalyClient {

    @GetMapping("/anomaly/list")
    Result<List<Map<String, Object>>> list(@RequestParam("taskId") Long taskId);

    @GetMapping("/anomaly/{anomalyId}")
    Result<Map<String, Object>> getInfo(@PathVariable("anomalyId") Long anomalyId);
}
