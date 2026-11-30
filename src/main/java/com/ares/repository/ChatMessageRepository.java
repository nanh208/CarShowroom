package com.ares.repository;

import com.ares.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findBySessionIdAndIdGreaterThanOrderByIdAsc(String sessionId, Long after);
    ChatMessage findFirstBySessionIdOrderByIdDesc(String sessionId);
    ChatMessage findFirstBySessionIdAndFromAdminFalseOrderByIdAsc(String sessionId);

    @Query("select distinct c.sessionId from ChatMessage c order by c.sessionId desc")
    List<String> distinctSessions();
}
