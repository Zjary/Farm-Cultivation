package org.zajry.farm_cultivation_common.domain.task;

import lombok.Data;
import java.util.Date;

/**
 * 农事任务对象 task_info
 */
@Data
public class TaskInfo {
    private Long taskId;
    private String taskNo;
    private String taskName;
    private String taskType;
    private Long planId;
    private Long plotId;
    private Long executorId;
    private String executorName;
    private Integer priority; // 任务优先等级(1高2中3低4)
    private Long parentTaskId; // 依赖的父任务ID
    private Date deadline;
    private String qualityStandard;
    private String status; // 0待领取1执行中2已完成3已逾期 4待验证5验收不通过
    private String delFlag;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;
    private String remark;

    // 冗余字段用于展示
    private String plotName;
    private String planName;
}
