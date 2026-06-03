package org.zajry.farm_cultivation_agent.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class AgentChatSession {

    private Long sessionId;
    private String sessionNo;
    private Long userId;
    private String title;
    private String modelName;
    /** 状态 0进行中 1已归档 */
    private String status;
    /** 删除标志 0存在 2删除 */
    private String delFlag;
    private String createBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    private String updateBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

}
