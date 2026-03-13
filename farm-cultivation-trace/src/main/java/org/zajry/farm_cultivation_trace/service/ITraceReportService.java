package org.zajry.farm_cultivation_trace.service;

import org.zajry.farm_cultivation_trace.domain.TraceReport;
import java.util.List;

/**
 * 溯源报告Service接口
 */
public interface ITraceReportService {
    TraceReport selectTraceReportById(Long reportId);
    List<TraceReport> selectTraceReportList(TraceReport traceReport);
    int insertTraceReport(TraceReport traceReport);
}
