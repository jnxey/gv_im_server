package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.Friend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FriendRepository extends JpaRepository<Friend, Long> {
    java.util.Optional<Friend> findByUserIdAndFriendId(Long userId, Long friendId);
    java.util.List<Friend> findByUserIdAndStatusOrderByGroupNameAscRemarkAsc(Long userId, com.gvchat.im.common.enums.FriendStatus status);
    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT f.groupName FROM Friend f WHERE f.userId = :userId ORDER BY f.groupName")
    java.util.List<String> findDistinctGroupNames(@org.springframework.data.repository.query.Param("userId") Long userId);
    long countByCreatedAtAfter(java.time.LocalDateTime after);
}
