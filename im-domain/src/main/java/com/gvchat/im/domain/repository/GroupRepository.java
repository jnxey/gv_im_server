package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    long countByCreatedAtAfter(java.time.LocalDateTime after);
}
