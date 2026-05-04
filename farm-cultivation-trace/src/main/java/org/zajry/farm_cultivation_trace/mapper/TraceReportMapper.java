package org.zajry.farm_cultivation_trace.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_trace.domain.TraceReport;
import java.util.List;

/**
 * 溯源报告Mapper接口
 */
@Mapper
public interface TraceReportMapper {
    TraceReport selectTraceReportById(Long reportId);
    List<TraceReport> selectTraceReportList(TraceReport traceReport);
    int insertTraceReport(TraceReport traceReport);
    int updateTraceReport(TraceReport traceReport);
    int deleteTraceReportById(Long reportId);
}
