package org.zajry.farm_cultivation_agent.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    /** 会话ID */
    private Long sessionId;

    /** AI回复内容 */
    private String message;

    /** 工具调用摘要（仅非流式接口返回） */
    private String toolCalls;

    /** 引用的数据来源 */
    private String sources;

}
