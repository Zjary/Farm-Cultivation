package org.zajry.farm_cultivation_agent.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class AgentChatMessage {

    private Long messageId;
    private Long sessionId;
    /** 角色: user / assistant / tool */
    private String role;
    /** 消息文本内容 */
    private String content;
    /** tool调用时的工具名称 */
    private String toolName;
    /** assistant消息中包含的tool_calls JSON */
    private String toolCallsJson;
    /** Token消耗估算 */
    private Integer tokenCount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}
