package org.zajry.farm_cultivation_task.domain;

import lombok.Data;
import java.util.Date;

/**
 * 任务验收记录对象 task_inspection
 */
@Data
public class TaskInspection {
    private Long inspectionId;
    private Long taskId;
    private Long inspectorId;
    private String inspectorName;
    private Integer score;
    private String inspectionOpinion;
    private String status; // 0通过 1不通过 2待审核
    private Date inspectionTime;

    /** 任务名称（冗余字段，通过 JOIN 获取） */
    private String taskName;
}
