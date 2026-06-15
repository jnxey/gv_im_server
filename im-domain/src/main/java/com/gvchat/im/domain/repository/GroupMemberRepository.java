package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    java.util.Optional<GroupMember> findByGroupIdAndUserId(Long groupId, Long userId);
    java.util.List<GroupMember> findByGroupIdOrderByJoinedAtAsc(Long groupId);
    java.util.List<GroupMember> findByUserId(Long userId);
    long countByGroupId(Long groupId);
}
