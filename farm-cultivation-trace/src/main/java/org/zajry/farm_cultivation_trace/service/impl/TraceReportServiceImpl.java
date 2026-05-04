package org.zajry.farm_cultivation_trace.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_trace.domain.TraceReport;
import org.zajry.farm_cultivation_trace.domain.TraceRecord;
import org.zajry.farm_cultivation_trace.mapper.TraceReportMapper;
import org.zajry.farm_cultivation_trace.mapper.TraceRecordMapper;
import org.zajry.farm_cultivation_trace.service.ITraceReportService;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 溯源报告Service业务层处理
 */
@Service
public class TraceReportServiceImpl implements ITraceReportService {
    @Autowired
    private TraceReportMapper traceReportMapper;

    @Autowired
    private TraceRecordMapper traceRecordMapper;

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

    @Override
    public int updateTraceReport(TraceReport traceReport) {
        return traceReportMapper.updateTraceReport(traceReport);
    }

    @Override
    public int deleteTraceReportById(Long reportId) {
        return traceReportMapper.deleteTraceReportById(reportId);
    }

    @Override
    public Map<String, Object> selectTraceStats() {
        List<TraceRecord> records = traceRecordMapper.selectTraceRecordList(new TraceRecord());
        List<TraceReport> reports = traceReportMapper.selectTraceReportList(new TraceReport());
        Map<String, Object> stats = new HashMap<>();
        stats.put("recordTotal", records.size());
        stats.put("reportTotal", reports.size());
        stats.put("byDay", records.stream()
                .filter(item -> item.getCreateTime() != null)
                .collect(Collectors.groupingBy(
                        item -> new SimpleDateFormat("yyyy-MM-dd").format(item.getCreateTime()),
                        Collectors.counting()
                )));
        return stats;
    }
}
