package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.PointLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PointLedgerRepository extends JpaRepository<PointLedger, Long> {
    org.springframework.data.domain.Page<PointLedger> findByUserIdOrderByCreatedAtDesc(Long userId, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<PointLedger> findByUserIdAndEntryTypeOrderByCreatedAtDesc(Long userId, com.gvchat.im.common.enums.PointEntryType entryType, org.springframework.data.domain.Pageable pageable);
}
