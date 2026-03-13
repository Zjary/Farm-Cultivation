package org.zajry.farm_cultivation_trace.domain;

import lombok.Data;
import java.util.Date;

/**
 * 溯源明细对象 trace_record
 */
@Data
public class TraceRecord {
    private Long traceId;
    private String traceNo;
    private Long cropId;
    private String cropName;
    private Long planId;
    private Long plotId;
    private Date startTime;
    private Date endTime;
    private String traceData; // longtext JSON
    private Date createTime;
    private Date updateTime;
    private String remark;
}
