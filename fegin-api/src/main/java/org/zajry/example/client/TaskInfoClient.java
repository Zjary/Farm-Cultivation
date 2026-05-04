package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import java.util.List;

@FeignClient(name = "farm-cultivation-task", contextId = "taskInfoClient", path = "/task")
public interface TaskInfoClient {
    @GetMapping("/info/list")
    Result<List<TaskInfo>> list(@RequestParam("planId") Long planId);
}
