package org.zajry.farm_cultivation_agent.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.zajry.farm_cultivation_agent.service.AgentAiService;
import org.zajry.farm_cultivation_agent.tool.AgentToolsFacade;

import java.time.Duration;

@Configuration
public class LangChain4jConfig {

    @Value("${agent.deepseek.api-key}")
    private String apiKey;

    @Value("${agent.deepseek.base-url}")
    private String baseUrl;

    @Value("${agent.deepseek.model}")
    private String modelName;

    @Value("${agent.deepseek.temperature}")
    private Double temperature;

    @Value("${agent.deepseek.max-tokens}")
    private Integer maxTokens;

    @Value("${agent.deepseek.timeout}")
    private Duration timeout;

    /**
     * 非流式模型，用于标题生成等非实时场景
     */
    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .timeout(timeout)
                .build();
    }

    /**
     * 流式模型，用于 SSE 实时对话
     */
    @Bean
    public StreamingChatLanguageModel streamingChatLanguageModel() {
        return OpenAiStreamingChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .timeout(timeout)
                .build();
    }

    /**
     * AiServices 自动构建的 Agent，注入所有 @Tool 方法
     */
    @Bean
    public AgentAiService agentAiService(StreamingChatLanguageModel streamingModel,
                                         AgentToolsFacade toolsFacade) {
        return AiServices.builder(AgentAiService.class)
                .streamingChatLanguageModel(streamingModel)
                .tools(toolsFacade)
                .build();
    }
}
