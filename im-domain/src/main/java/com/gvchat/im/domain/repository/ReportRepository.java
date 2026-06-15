package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    boolean existsByReporterIdAndTargetIdAndStatus(Long reporterId, Long targetId, com.gvchat.im.common.enums.ReportStatus status);
    org.springframework.data.domain.Page<Report> findByStatus(com.gvchat.im.common.enums.ReportStatus status, org.springframework.data.domain.Pageable pageable);
    long countByStatus(com.gvchat.im.common.enums.ReportStatus status);
}
