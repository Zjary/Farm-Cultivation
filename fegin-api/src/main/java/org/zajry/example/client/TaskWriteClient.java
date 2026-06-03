package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.zajry.farm_cultivation_common.domain.Result;
import java.util.Map;

/**
 * Agent 写操作：创建任务、更新异常
 */
@FeignClient(name = "farm-cultivation-task", contextId = "taskWriteClient", path = "/task")
public interface TaskWriteClient {

    /** 创建农事任务 */
    @PostMapping("/info")
    Result<Integer> addTask(@RequestBody Map<String, Object> taskInfo);

    /** 更新异常报告（写回诊断结果和治疗方案） */
    @PutMapping("/anomaly")
    Result<Integer> updateAnomaly(@RequestBody Map<String, Object> anomaly);
}
