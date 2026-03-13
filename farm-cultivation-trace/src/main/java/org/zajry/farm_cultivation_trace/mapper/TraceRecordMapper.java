package org.zajry.farm_cultivation_trace.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_trace.domain.TraceRecord;
import java.util.List;

/**
 * 溯源明细Mapper接口
 */
@Mapper
public interface TraceRecordMapper {
    TraceRecord selectTraceRecordById(Long traceId);
    TraceRecord selectTraceRecordByNo(String traceNo);
    List<TraceRecord> selectTraceRecordList(TraceRecord traceRecord);
    int insertTraceRecord(TraceRecord traceRecord);
    int updateTraceRecord(TraceRecord traceRecord);
    int deleteTraceRecordById(Long traceId);
}
