package org.zajry.farm_cultivation_trace.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_trace.domain.TraceRecord;
import org.zajry.farm_cultivation_trace.mapper.TraceRecordMapper;
import org.zajry.farm_cultivation_trace.service.ITraceRecordService;
import java.util.List;

/**
 * 溯源明细Service业务层处理
 */
@Service
public class TraceRecordServiceImpl implements ITraceRecordService {
    @Autowired
    private TraceRecordMapper traceRecordMapper;

    @Override
    public TraceRecord selectTraceRecordById(Long traceId) {
        return traceRecordMapper.selectTraceRecordById(traceId);
    }

    @Override
    public TraceRecord selectTraceRecordByNo(String traceNo) {
        return traceRecordMapper.selectTraceRecordByNo(traceNo);
    }

    @Override
    public List<TraceRecord> selectTraceRecordList(TraceRecord traceRecord) {
        return traceRecordMapper.selectTraceRecordList(traceRecord);
    }

    @Override
    public int insertTraceRecord(TraceRecord traceRecord) {
        return traceRecordMapper.insertTraceRecord(traceRecord);
    }

    @Override
    public int updateTraceRecord(TraceRecord traceRecord) {
        return traceRecordMapper.updateTraceRecord(traceRecord);
    }

    @Override
    public int deleteTraceRecordById(Long traceId) {
        return traceRecordMapper.deleteTraceRecordById(traceId);
    }

    @Override
    public String generateTraceData(Long planId) {
        // TODO: 调用其他微服务获取数据并聚合成JSON
        // 例如：获取种植计划信息、投入品使用信息、农事任务执行信息等
        return "{\"planId\":" + planId + ", \"status\":\"mock data\"}";
    }
}
