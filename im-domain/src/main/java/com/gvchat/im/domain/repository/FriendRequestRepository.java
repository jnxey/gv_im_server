package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.FriendRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {
    java.util.List<FriendRequest> findByToUserIdAndStatusOrderByCreatedAtDesc(Long toUserId, com.gvchat.im.common.enums.FriendRequestStatus status);
    boolean existsByFromUserIdAndToUserIdAndStatus(Long fromUserId, Long toUserId, com.gvchat.im.common.enums.FriendRequestStatus status);
}
