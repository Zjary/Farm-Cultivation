package org.zajry.farm_cultivation_task.domain;

import lombok.Data;
import java.util.Date;

/**
 * 任务执行反馈对象 task_execution
 */
@Data
public class TaskExecution {
    private Long executionId;
    private Long taskId;
    private Date signinTime;
    private Date startTime;
    private Date endTime;
    private String weather;
    private String content;
    private String usageData; // JSON
    private String photos; // JSON
    private String videos; // JSON
    private String status; // 0执行中 1已完成
    private Date createTime;
    private Date updateTime;
}
