package org.zajry.farm_cultivation_agent.service.impl;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.zajry.farm_cultivation_agent.domain.AgentChatMessage;
import org.zajry.farm_cultivation_agent.domain.AgentChatSession;
import org.zajry.farm_cultivation_agent.domain.ChatRequest;
import org.zajry.farm_cultivation_agent.domain.ChatResponse;
import org.zajry.farm_cultivation_agent.service.AgentAiService;
import org.zajry.farm_cultivation_agent.service.IAgentChatService;
import org.zajry.farm_cultivation_agent.service.IChatSessionService;

import java.io.IOException;
import java.util.Date;
import java.util.List;

@Service
public class AgentChatServiceImpl implements IAgentChatService {

    private static final Logger log = LoggerFactory.getLogger(AgentChatServiceImpl.class);

    @Autowired
    private AgentAiService agentAiService;

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    @Autowired
    private IChatSessionService sessionService;

    /** 对话历史消息数上限 */
    private static final int MAX_HISTORY_MESSAGES = 20;

    @Override
    public ChatResponse processMessage(Long userId, ChatRequest request) {
        AgentChatSession session = resolveSession(userId, request);

        // 保存用户消息
        saveUserMessage(session.getSessionId(), request.getMessage());

        // 构建完整 Prompt
        String fullPrompt = buildFullPrompt(request);

        // 调用 Agent
        String response;
        try {
            response = agentAiService.chat(fullPrompt);
        } catch (Exception e) {
            log.error("Agent chat error for session {}", session.getSessionId(), e);
            response = "抱歉，AI 服务暂时不可用，请稍后重试。错误信息：" + e.getMessage();
        }

        // 保存助手消息
        saveAssistantMessage(session.getSessionId(), response);

        return new ChatResponse(session.getSessionId(), response, null, null);
    }

    @Override
    public void processMessageStreaming(Long userId, ChatRequest request, SseEmitter emitter) {
        AgentChatSession session;
        try {
            session = resolveSession(userId, request);
            saveUserMessage(session.getSessionId(), request.getMessage());
        } catch (Exception e) {
            sendSseEvent(emitter, "error", "{\"msg\":\"" + escapeJson(e.getMessage()) + "\"}");
            emitter.completeWithError(e);
            return;
        }

        String fullPrompt = buildFullPrompt(request);
        StringBuilder fullResponse = new StringBuilder();

        try {
            agentAiService.chatStream(fullPrompt)
                    .onNext(partial -> {
                        fullResponse.append(partial);
                        sendSseEvent(emitter, "token",
                                "{\"type\":\"token\",\"content\":\"" + escapeJson(partial) + "\"}");
                    })
                    .onToolExecuted(toolExecution -> {
                        String toolName = toolExecution.request().name();
                        log.info("Agent tool executed: {} for session {}", toolName, session.getSessionId());
                        sendSseEvent(emitter, "tool_call",
                                "{\"type\":\"tool_call\",\"tool\":\"" + escapeJson(toolName) + "\"}");
                    })
                    .onComplete(response -> {
                        String finalContent = fullResponse.toString();
                        saveAssistantMessage(session.getSessionId(), finalContent);
                        sendSseEvent(emitter, "done",
                                "{\"type\":\"done\",\"sessionId\":" + session.getSessionId()
                                        + ",\"messageId\":" + getLastMessageId(session.getSessionId()) + "}");
                        emitter.complete();
                    })
                    .onError(error -> {
                        log.error("Agent streaming error for session {}", session.getSessionId(), error);
                        String partialContent = fullResponse.toString();
                        if (!partialContent.isEmpty()) {
                            saveAssistantMessage(session.getSessionId(),
                                    partialContent + "\n\n[回复中断: " + error.getMessage() + "]");
                        }
                        sendSseEvent(emitter, "error",
                                "{\"type\":\"error\",\"msg\":\"" + escapeJson(error.getMessage()) + "\"}");
                        emitter.completeWithError(error);
                    })
                    .start();

        } catch (Exception e) {
            log.error("Failed to start agent stream for session {}", session.getSessionId(), e);
            sendSseEvent(emitter, "error",
                    "{\"type\":\"error\",\"msg\":\"" + escapeJson(e.getMessage()) + "\"}");
            emitter.completeWithError(e);
        }
    }

    // ========================
    // Private Helpers
    // ========================

    private AgentChatSession resolveSession(Long userId, ChatRequest request) {
        if (request.getSessionId() != null) {
            AgentChatSession session = sessionService.getSession(request.getSessionId());
            if (session != null) {
                return session;
            }
        }
        // 创建新会话
        String title = generateTitle(request.getMessage());
        return sessionService.createSession(userId, title);
    }

    private String generateTitle(String firstMessage) {
        if (firstMessage == null || firstMessage.isBlank()) {
            return "新对话";
        }
        try {
            String prompt = "请用不超过15个字概括以下问题的主题，只返回概括文字，不要加引号或解释：\n" + firstMessage;
            String title = chatLanguageModel.generate(prompt);
            if (title != null && !title.isBlank()) {
                return title.length() > 30 ? title.substring(0, 30) : title;
            }
        } catch (Exception e) {
            log.warn("Title generation failed, using fallback", e);
        }
        // Fallback: 取前20个字符
        return firstMessage.length() > 20 ? firstMessage.substring(0, 20) + "..." : firstMessage;
    }

    /**
     * 构建发送给 LLM 的完整 Prompt。
     * 包含系统角色定义、上下文参数、数据库中的历史对话。
     */
    private String buildFullPrompt(ChatRequest request) {
        StringBuilder sb = new StringBuilder();

        // 系统角色定义
        sb.append("你是一个智慧农业AI助手「农小智」，服务于现代化农场管理系统。\n\n");

        sb.append("你的核心能力（含读写）：\n");
        sb.append("1. 种植计划创建：先引导用户查看空闲地块(listAvailablePlots)和可用作物(listCropVarieties)，");
        sb.append("帮用户匹配最合适的地块和品种，确认信息后调用 createPlantingPlan 创建计划。\n");
        sb.append("2. 农事任务自动生成：分析种植计划的作物品种、生长周期、地块环境，");
        sb.append("生成播种→施肥→灌溉→除草→喷药→采收任务序列。");
        sb.append("用户确认后，调用 createFarmingTasks 将任务写入数据库。\n");
        sb.append("3. 病虫害智能诊断：分析异常报告症状描述+照片URL，诊断病虫害类型，");
        sb.append("推荐防治方案和具体产品。用户确认后，调用 updateAnomalyWithDiagnosis 写回诊断结论。\n");
        sb.append("4. 投入品智能补货建议：分析库存状态、消耗趋势、执行中计划，");
        sb.append("给出补货清单。用户确认后，调用 createReplenishmentStockIn 创建入库记录。\n\n");

        sb.append("工作流程（重要！）：\n");
        sb.append("- 第一步「分析」：先用读取类工具查真实数据\n");
        sb.append("- 第二步「建议」：基于数据给出专业分析\n");
        sb.append("- 第三步「确认」：明确询问用户「是否执行？」\n");
        sb.append("- 第四步「执行」：用户说\"确认\"\"好\"\"可以\"\"执行\"后才调用写入工具！\n");
        sb.append("- 绝对禁止未经用户确认就调用写入工具！\n\n");

        sb.append("工作原则：\n");
        sb.append("- 务必使用工具函数查询真实数据后再下结论\n");
        sb.append("- 回答要专业、具体、可操作，包含具体数字和时间\n");
        sb.append("- 信息不足时主动询问（如计划ID、地块等）\n\n");

        // 注入上下文参数
        sb.append("【当前上下文】\n");
        if (request.getPlanId() != null) {
            sb.append("- 用户关注的种植计划ID: ").append(request.getPlanId()).append("\n");
        }
        if (request.getAnomalyId() != null) {
            sb.append("- 用户关注的异常报告ID: ").append(request.getAnomalyId()).append("\n");
        }
        sb.append("\n");

        // 注入对话历史
        if (request.getSessionId() != null) {
            List<AgentChatMessage> history = sessionService.getMessages(request.getSessionId());
            if (history != null && !history.isEmpty()) {
                // 只取最近 N 条
                int start = Math.max(0, history.size() - MAX_HISTORY_MESSAGES);
                sb.append("【历史对话】\n");
                for (int i = start; i < history.size(); i++) {
                    AgentChatMessage msg = history.get(i);
                    if ("user".equals(msg.getRole())) {
                        sb.append("用户：").append(msg.getContent()).append("\n");
                    } else if ("assistant".equals(msg.getRole())) {
                        // 截断过长的历史助手回复
                        String content = msg.getContent();
                        if (content != null && content.length() > 2000) {
                            content = content.substring(0, 2000) + "...";
                        }
                        sb.append("农小智：").append(content).append("\n");
                    }
                }
                sb.append("\n");
            }
        }

        // 用户当前消息
        sb.append("【用户当前消息】\n");
        sb.append(request.getMessage());

        return sb.toString();
    }

    private void saveUserMessage(Long sessionId, String content) {
        AgentChatMessage msg = new AgentChatMessage();
        msg.setSessionId(sessionId);
        msg.setRole("user");
        msg.setContent(content);
        msg.setCreateTime(new Date());
        sessionService.saveMessage(msg);
    }

    private void saveAssistantMessage(Long sessionId, String content) {
        AgentChatMessage msg = new AgentChatMessage();
        msg.setSessionId(sessionId);
        msg.setRole("assistant");
        msg.setContent(content);
        msg.setTokenCount(estimateTokens(content));
        msg.setCreateTime(new Date());
        sessionService.saveMessage(msg);
    }

    private Long getLastMessageId(Long sessionId) {
        List<AgentChatMessage> messages = sessionService.getMessages(sessionId);
        if (messages != null && !messages.isEmpty()) {
            return messages.get(messages.size() - 1).getMessageId();
        }
        return null;
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        // 粗略估算：中文每字约1 token，英文每4字符约1 token
        return text.length() / 2;
    }

    private void sendSseEvent(SseEmitter emitter, String eventName, String data) {
        try {
            emitter.send(SseEmitter.event()
                    .name(eventName)
                    .data(data));
        } catch (IOException e) {
            log.debug("SSE client disconnected during send", e);
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
