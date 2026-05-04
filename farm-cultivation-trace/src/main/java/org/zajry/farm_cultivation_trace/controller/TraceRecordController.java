package org.zajry.farm_cultivation_trace.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_trace.domain.TraceGenerateResult;
import org.zajry.farm_cultivation_trace.domain.TraceRecord;
import org.zajry.farm_cultivation_trace.service.ITraceRecordService;
import java.util.List;

/**
 * 溯源明细Controller
 */
@RestController
@RequestMapping("/record")
public class TraceRecordController {
    @Autowired
    private ITraceRecordService traceRecordService;

    @GetMapping("/list")
    public Result<List<TraceRecord>> list(TraceRecord traceRecord) {
        return Result.success(traceRecordService.selectTraceRecordList(traceRecord));
    }

    @GetMapping("/{traceId}")
    public Result<TraceRecord> getInfo(@PathVariable("traceId") Long traceId) {
        return Result.success(traceRecordService.selectTraceRecordById(traceId));
    }

    @GetMapping("/no/{traceNo}")
    public Result<TraceRecord> getByNo(@PathVariable("traceNo") String traceNo) {
        return Result.success(traceRecordService.selectTraceRecordByNo(traceNo));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody TraceRecord traceRecord) {
        return Result.success(traceRecordService.insertTraceRecord(traceRecord));
    }

    @PutMapping
    public Result<Integer> edit(@RequestBody TraceRecord traceRecord) {
        return Result.success(traceRecordService.updateTraceRecord(traceRecord));
    }

    @DeleteMapping("/{traceId}")
    public Result<Integer> remove(@PathVariable("traceId") Long traceId) {
        return Result.success(traceRecordService.deleteTraceRecordById(traceId));
    }

    @PostMapping("/generate/{planId}")
    public Result<TraceGenerateResult> generate(@PathVariable("planId") Long planId) {
        try {
            return Result.success(traceRecordService.generateTraceData(planId));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
}
