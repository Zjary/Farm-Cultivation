package org.zajry.farm_cultivation_agent.service;

import org.zajry.farm_cultivation_agent.domain.AgentChatMessage;
import org.zajry.farm_cultivation_agent.domain.AgentChatSession;

import java.util.List;

public interface IChatSessionService {

    AgentChatSession createSession(Long userId, String title);

    AgentChatSession getSession(Long sessionId);

    List<AgentChatSession> listSessions(Long userId);

    void saveMessage(AgentChatMessage message);

    List<AgentChatMessage> getMessages(Long sessionId);

    void deleteSession(Long sessionId);
}
