package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.zajry.farm_cultivation_common.domain.Result;

import java.util.List;
import java.util.Map;

@FeignClient(name = "farm-cultivation-task", contextId = "taskInspectionClient", path = "/task")
public interface TaskInspectionClient {
    @GetMapping("/inspection/list")
    Result<List<Map<String, Object>>> list(@RequestParam("taskId") Long taskId);
}
