package org.zajry.farm_cultivation_trace.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_trace.domain.TraceReport;
import org.zajry.farm_cultivation_trace.service.ITraceReportService;
import java.util.List;

/**
 * 溯源报告Controller
 */
@RestController
@RequestMapping("/report")
public class TraceReportController {
    @Autowired
    private ITraceReportService traceReportService;

    @GetMapping("/list")
    public Result<List<TraceReport>> list(TraceReport traceReport) {
        return Result.success(traceReportService.selectTraceReportList(traceReport));
    }

    @GetMapping("/{reportId}")
    public Result<TraceReport> getInfo(@PathVariable("reportId") Long reportId) {
        return Result.success(traceReportService.selectTraceReportById(reportId));
    }

    @PostMapping
    public Result<Integer> add(@RequestBody TraceReport traceReport) {
        return Result.success(traceReportService.insertTraceReport(traceReport));
    }
}
