package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.MiniappServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MiniappServiceItemRepository extends JpaRepository<MiniappServiceItem, Integer> {
    org.springframework.data.domain.Page<MiniappServiceItem> findByTypeId(Integer typeId, org.springframework.data.domain.Pageable pageable);
    java.util.List<MiniappServiceItem> findByStatusOrderByIsTopDescSortOrderAscIdAsc(Boolean status);
    long countByTypeId(Integer typeId);
}
