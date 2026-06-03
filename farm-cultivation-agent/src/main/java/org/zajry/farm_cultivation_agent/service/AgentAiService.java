package org.zajry.farm_cultivation_agent.service;

import dev.langchain4j.service.TokenStream;

/**
 * LangChain4j AiServices 接口。
 * 方法签名决定调用方式：String = 非流式, TokenStream = 流式
 */
public interface AgentAiService {

    /**
     * 同步对话（用于标题生成等场景）
     */
    String chat(String userMessage);

    /**
     * 流式对话（用于 SSE 实时推送）
     */
    TokenStream chatStream(String userMessage);
}
