package org.zajry.farm_cultivation_trace.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_trace.domain.TraceReport;
import org.zajry.farm_cultivation_trace.mapper.TraceReportMapper;
import org.zajry.farm_cultivation_trace.service.ITraceReportService;
import java.util.List;

/**
 * 溯源报告Service业务层处理
 */
@Service
public class TraceReportServiceImpl implements ITraceReportService {
    @Autowired
    private TraceReportMapper traceReportMapper;

    @Override
    public TraceReport selectTraceReportById(Long reportId) {
        return traceReportMapper.selectTraceReportById(reportId);
    }

    @Override
    public List<TraceReport> selectTraceReportList(TraceReport traceReport) {
        return traceReportMapper.selectTraceReportList(traceReport);
    }

    @Override
    public int insertTraceReport(TraceReport traceReport) {
        return traceReportMapper.insertTraceReport(traceReport);
    }
}
