package org.zajry.farm_cultivation_trace.service.impl;

import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.example.client.InputUsageClient;
import org.zajry.example.client.PlantPlanClient;
import org.zajry.example.client.TaskInfoClient;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.domain.input.InputUsageRecord;
import org.zajry.farm_cultivation_common.domain.plant.PlantPlan;
import org.zajry.farm_cultivation_common.domain.task.TaskInfo;
import org.zajry.farm_cultivation_trace.domain.TraceRecord;
import org.zajry.farm_cultivation_trace.mapper.TraceRecordMapper;
import org.zajry.farm_cultivation_trace.service.ITraceRecordService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 溯源明细Service业务层处理
 */
@Service
public class TraceRecordServiceImpl implements ITraceRecordService {
    @Autowired
    private TraceRecordMapper traceRecordMapper;

    @Autowired
    private PlantPlanClient plantPlanClient;

    @Autowired
    private InputUsageClient inputUsageClient;

    @Autowired
    private TaskInfoClient taskInfoClient;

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
        Map<String, Object> traceMap = new HashMap<>();

        // 1. 获取种植计划信息
        Result<PlantPlan> planResult = plantPlanClient.getInfo(planId);
        if (planResult != null && planResult.getCode() == 200) {
            traceMap.put("plan", planResult.getData());
        }

        // 2. 获取投入品使用信息
        Result<List<InputUsageRecord>> usageResult = inputUsageClient.list(planId);
        if (usageResult != null && usageResult.getCode() == 200) {
            traceMap.put("inputUsages", usageResult.getData());
        }

        // 3. 获取农事任务执行信息
        Result<List<TaskInfo>> taskResult = taskInfoClient.list(planId);
        if (taskResult != null && taskResult.getCode() == 200) {
            traceMap.put("tasks", taskResult.getData());
        }

        return JSON.toJSONString(traceMap);
    }
}
