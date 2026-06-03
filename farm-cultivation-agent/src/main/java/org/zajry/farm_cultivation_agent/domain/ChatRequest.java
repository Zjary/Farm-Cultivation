package org.zajry.farm_cultivation_agent.domain;

import lombok.Data;

@Data
public class ChatRequest {

    /** 会话ID，为空时创建新会话 */
    private Long sessionId;

    /** 用户消息内容 */
    private String message;

    /** 关联的种植计划ID（可选，用于上下文） */
    private Long planId;

    /** 关联的异常报告ID（可选，用于上下文） */
    private Long anomalyId;

}
