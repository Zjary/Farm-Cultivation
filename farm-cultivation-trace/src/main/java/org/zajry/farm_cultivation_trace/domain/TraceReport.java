package org.zajry.farm_cultivation_trace.domain;

import lombok.Data;
import java.util.Date;

/**
 * 溯源报告对象 trace_report
 */
@Data
public class TraceReport {
    private Long reportId;
    private Long traceId;
    private String traceNo;
    private String reportName;
    private String reportUrl;
    private String createBy;
    private Date createTime;
}
