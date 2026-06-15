package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.MessageReadStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageReadStatusRepository extends JpaRepository<MessageReadStatus, Long> {
    void deleteByMsgId(String msgId);
    void deleteByMsgIdIn(java.util.Collection<String> msgIds);
    java.util.List<MessageReadStatus> findByUserIdAndMsgIdIn(Long userId, java.util.Collection<String> msgIds);
}
