package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.UserSticker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserStickerRepository extends JpaRepository<UserSticker, Integer> {
    java.util.List<UserSticker> findByUserIdOrderBySortOrderAscCreatedAtAsc(Long userId);
    long countByUserId(Long userId);
    org.springframework.data.domain.Page<UserSticker> findAllByOrderByCreatedAtDesc(org.springframework.data.domain.Pageable pageable);
}
