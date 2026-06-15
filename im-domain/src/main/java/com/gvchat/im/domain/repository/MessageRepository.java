package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    java.util.Optional<Message> findByMsgId(String msgId);
    java.util.Optional<Message> findByClientMsgId(String clientMsgId);
    long countByCreatedAtAfter(java.time.LocalDateTime after);
    void deleteByMsgId(String msgId);
    org.springframework.data.domain.Page<Message> findByFromUserIdOrToIdOrderByCreatedAtDesc(Long fromUserId, String toId, org.springframework.data.domain.Pageable pageable);
}
