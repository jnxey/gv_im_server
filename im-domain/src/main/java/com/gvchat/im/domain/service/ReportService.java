package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.CreateReportDto;
import com.gvchat.im.common.enums.ReportStatus;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.Report;
import com.gvchat.im.domain.repository.ReportRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReportService {
    private final ReportRepository reportRepository;

public Report create(Long reporterId, CreateReportDto dto) {
        if (reportRepository.existsByReporterIdAndTargetIdAndStatus(reporterId, dto.getTargetId(), ReportStatus.PENDING)) {
            throw new ApiException(HttpStatus.CONFLICT, "Report already pending");
        }
        Report report = Report.builder()
                .reporterId(reporterId).targetId(dto.getTargetId())
                .reason(dto.getReason()).description(dto.getDescription())
                .evidence(dto.getEvidence()).status(ReportStatus.PENDING)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
        return reportRepository.save(report);
    }
}
