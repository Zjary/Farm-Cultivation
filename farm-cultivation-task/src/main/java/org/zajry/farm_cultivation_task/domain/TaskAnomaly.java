package org.zajry.farm_cultivation_task.domain;

import lombok.Data;
import java.util.Date;

/**
 * 异常上报记录对象 task_anomaly
 */
@Data
public class TaskAnomaly {
    private Long anomalyId;
    private Long taskId;
    private String type;
    private Long plotId;
    private Long reporterId;
    private String reporterName;
    private String content;
    private String photos;
    private String status; // 0待处理 1处理中 2已处理
    private Date createTime;
    private Date updateTime;

    // 冗余字段用于展示
    private String plotName;
}
