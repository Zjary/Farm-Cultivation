package org.zajry.farm_cultivation_trace.service;

import org.zajry.farm_cultivation_trace.domain.TraceReport;
import java.util.List;
import java.util.Map;

/**
 * 溯源报告Service接口
 */
public interface ITraceReportService {
    TraceReport selectTraceReportById(Long reportId);
    List<TraceReport> selectTraceReportList(TraceReport traceReport);
    int insertTraceReport(TraceReport traceReport);
    int updateTraceReport(TraceReport traceReport);
    int deleteTraceReportById(Long reportId);
    Map<String, Object> selectTraceStats();
}
