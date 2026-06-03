package org.zajry.farm_cultivation_agent.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zajry.farm_cultivation_agent.domain.AgentChatMessage;
import org.zajry.farm_cultivation_agent.domain.AgentChatSession;
import org.zajry.farm_cultivation_agent.mapper.AgentChatMessageMapper;
import org.zajry.farm_cultivation_agent.mapper.AgentChatSessionMapper;
import org.zajry.farm_cultivation_agent.service.IChatSessionService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class ChatSessionServiceImpl implements IChatSessionService {

    @Autowired
    private AgentChatSessionMapper sessionMapper;

    @Autowired
    private AgentChatMessageMapper messageMapper;

    @Override
    public AgentChatSession createSession(Long userId, String title) {
        AgentChatSession session = new AgentChatSession();
        session.setSessionNo(generateSessionNo());
        session.setUserId(userId);
        session.setTitle(title != null && title.length() > 200 ? title.substring(0, 200) : title);
        session.setModelName("deepseek-chat");
        session.setStatus("0");
        session.setDelFlag("0");
        session.setCreateBy(String.valueOf(userId));
        session.setCreateTime(new Date());
        sessionMapper.insertSession(session);
        return session;
    }

    @Override
    public AgentChatSession getSession(Long sessionId) {
        return sessionMapper.selectSessionById(sessionId);
    }

    @Override
    public List<AgentChatSession> listSessions(Long userId) {
        AgentChatSession query = new AgentChatSession();
        query.setUserId(userId);
        return sessionMapper.selectSessionList(query);
    }

    @Override
    public void saveMessage(AgentChatMessage message) {
        if (message.getCreateTime() == null) {
            message.setCreateTime(new Date());
        }
        messageMapper.insertMessage(message);
    }

    @Override
    public List<AgentChatMessage> getMessages(Long sessionId) {
        return messageMapper.selectMessagesBySessionId(sessionId);
    }

    @Override
    public void deleteSession(Long sessionId) {
        sessionMapper.deleteSessionById(sessionId);
    }

    private String generateSessionNo() {
        String dateStr = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int random = (int) (Math.random() * 900) + 100;
        return "AG" + dateStr + random;
    }
}
