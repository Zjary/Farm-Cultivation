package org.zajry.farm_cultivation_agent.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.zajry.farm_cultivation_agent.domain.AgentChatMessage;
import java.util.List;

@Mapper
public interface AgentChatMessageMapper {

    AgentChatMessage selectMessageById(Long messageId);

    List<AgentChatMessage> selectMessagesBySessionId(Long sessionId);

    int insertMessage(AgentChatMessage message);

    int deleteMessagesBySessionId(Long sessionId);
}
