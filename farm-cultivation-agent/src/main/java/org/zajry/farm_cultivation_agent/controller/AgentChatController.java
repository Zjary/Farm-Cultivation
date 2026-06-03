package org.zajry.farm_cultivation_agent.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.zajry.farm_cultivation_agent.domain.AgentChatMessage;
import org.zajry.farm_cultivation_agent.domain.AgentChatSession;
import org.zajry.farm_cultivation_agent.domain.ChatRequest;
import org.zajry.farm_cultivation_agent.domain.ChatResponse;
import org.zajry.farm_cultivation_agent.service.IAgentChatService;
import org.zajry.farm_cultivation_agent.service.IChatSessionService;
import org.zajry.farm_cultivation_common.annotation.RequiresPermissions;
import org.zajry.farm_cultivation_common.domain.Result;
import org.zajry.farm_cultivation_common.utils.JwtUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("")
public class AgentChatController {

    @Autowired
    private IAgentChatService agentChatService;

    @Autowired
    private IChatSessionService sessionService;

    /**
     * 非流式对话 — 同步返回完整回复
     */
    @PostMapping("/chat")
    @RequiresPermissions("agent:chat")
    public Result<ChatResponse> chat(@RequestBody ChatRequest request, HttpServletRequest httpRequest) {
        Long userId = extractUserId(httpRequest);
        ChatResponse response = agentChatService.processMessage(userId, request);
        return Result.success(response);
    }

    /**
     * SSE 流式对话 — 逐 token 推送
     * Event 类型:
     *   token      — 文本片段 {"type":"token","content":"..."}
     *   tool_call  — 工具调用  {"type":"tool_call","tool":"getPlantPlanDetail"}
     *   done       — 完成      {"type":"done","sessionId":123}
     *   error      — 错误      {"type":"error","msg":"..."}
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestBody ChatRequest request, HttpServletRequest httpRequest) {
        Long userId = extractUserId(httpRequest);
        // 5 分钟超时
        SseEmitter emitter = new SseEmitter(300000L);

        // 在独立线程中执行，避免阻塞主线程
        new Thread(() -> {
            agentChatService.processMessageStreaming(userId, request, emitter);
        }).start();

        return emitter;
    }

    /**
     * 获取当前用户的会话列表
     */
    @GetMapping("/session/list")
    public Result<List<AgentChatSession>> listSessions(HttpServletRequest httpRequest) {
        Long userId = extractUserId(httpRequest);
        return Result.success(sessionService.listSessions(userId));
    }

    /**
     * 获取指定会话的消息历史
     */
    @GetMapping("/session/{sessionId}/messages")
    public Result<List<AgentChatMessage>> getMessages(@PathVariable Long sessionId) {
        return Result.success(sessionService.getMessages(sessionId));
    }

    /**
     * 删除（软删除）指定会话
     */
    @DeleteMapping("/session/{sessionId}")
    public Result<Integer> deleteSession(@PathVariable Long sessionId) {
        sessionService.deleteSession(sessionId);
        return Result.success(1);
    }

    private Long extractUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return JwtUtils.getUserIdFromToken(token);
        }
        // 如果没有 token，尝试从 request attribute 获取（由 PermissionInterceptor 设置）
        Object userId = request.getAttribute("userId");
        if (userId != null) {
            return Long.valueOf(userId.toString());
        }
        throw new RuntimeException("未登录或登录已过期");
    }
}
