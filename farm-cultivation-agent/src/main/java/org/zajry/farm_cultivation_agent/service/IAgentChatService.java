package org.zajry.farm_cultivation_agent.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.zajry.farm_cultivation_agent.domain.ChatRequest;
import org.zajry.farm_cultivation_agent.domain.ChatResponse;

public interface IAgentChatService {

    /**
     * 同步对话（非流式）
     */
    ChatResponse processMessage(Long userId, ChatRequest request);

    /**
     * SSE 流式对话
     */
    void processMessageStreaming(Long userId, ChatRequest request, SseEmitter emitter);
}
