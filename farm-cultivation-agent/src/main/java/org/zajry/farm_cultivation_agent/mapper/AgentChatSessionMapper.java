package org.zajry.farm_cultivation_agent.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_agent.domain.AgentChatSession;
import java.util.List;

@Mapper
public interface AgentChatSessionMapper {

    AgentChatSession selectSessionById(Long sessionId);

    List<AgentChatSession> selectSessionList(AgentChatSession session);

    int insertSession(AgentChatSession session);

    int updateSession(AgentChatSession session);

    int deleteSessionById(Long sessionId);
}
