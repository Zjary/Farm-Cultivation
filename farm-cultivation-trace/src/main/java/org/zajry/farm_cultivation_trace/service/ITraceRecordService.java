package org.zajry.farm_cultivation_trace.service;

import org.zajry.farm_cultivation_trace.domain.TraceRecord;
import org.zajry.farm_cultivation_trace.domain.TraceGenerateResult;
import java.util.List;

/**
 * 溯源明细Service接口
 */
public interface ITraceRecordService {
    TraceRecord selectTraceRecordById(Long traceId);
    TraceRecord selectTraceRecordByNo(String traceNo);
    List<TraceRecord> selectTraceRecordList(TraceRecord traceRecord);
    int insertTraceRecord(TraceRecord traceRecord);
    int updateTraceRecord(TraceRecord traceRecord);
    int deleteTraceRecordById(Long traceId);

    /**
     * 生成溯源数据
     */
    TraceGenerateResult generateTraceData(Long planId);
}
