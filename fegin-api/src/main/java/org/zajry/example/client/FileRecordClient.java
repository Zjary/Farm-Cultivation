package org.zajry.example.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.zajry.farm_cultivation_common.domain.Result;

import java.util.List;
import java.util.Map;

@FeignClient(name = "farm-cultivation-file", contextId = "fileRecordClient", path = "/file/file")
public interface FileRecordClient {

    @PostMapping("/archive")
    Result<Map<String, Object>> archive(@RequestBody Map<String, Object> fileRecord,
                                        @RequestParam(value = "bizId", required = false) Long bizId,
                                        @RequestParam(value = "bizSubType", required = false) String bizSubType);

    @GetMapping("/biz/list")
    Result<List<Map<String, Object>>> listBizFiles(@RequestParam("bizType") String bizType,
                                                   @RequestParam("bizId") Long bizId);
}
