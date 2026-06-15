package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.AdminListViolationsDto;
import com.gvchat.im.common.dto.CreateSensitiveWordDto;
import com.gvchat.im.common.dto.CreateViolationDto;
import com.gvchat.im.common.dto.HandleReportDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.common.dto.UpdateSensitiveWordDto;
import com.gvchat.im.common.enums.ReportStatus;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.Report;
import com.gvchat.im.domain.entity.SensitiveWord;
import com.gvchat.im.domain.entity.Violation;
import com.gvchat.im.domain.repository.ReportRepository;
import com.gvchat.im.domain.repository.SensitiveWordRepository;
import com.gvchat.im.domain.repository.ViolationRepository;
import java.time.LocalDateTime;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminSecurityService {
    private final SensitiveWordRepository sensitiveWordRepository;
    private final ViolationRepository violationRepository;
    private final ReportRepository reportRepository;

public SensitiveWord createSensitiveWord(CreateSensitiveWordDto dto) {
        SensitiveWord word = SensitiveWord.builder()
                .word(dto.getWord()).category(dto.getCategory())
                .level(dto.getLevel() != null ? dto.getLevel() : com.gvchat.im.common.enums.SensitiveWordLevel.MEDIUM)
                .enabled(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
        return sensitiveWordRepository.save(word);
    }

    public SensitiveWord updateSensitiveWord(Long id, UpdateSensitiveWordDto dto) {
        SensitiveWord word = sensitiveWordRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Word not found"));
        if (dto.getWord() != null) word.setWord(dto.getWord());
        if (dto.getCategory() != null) word.setCategory(dto.getCategory());
        if (dto.getLevel() != null) word.setLevel(dto.getLevel());
        if (dto.getEnabled() != null) word.setEnabled(dto.getEnabled());
        word.setUpdatedAt(LocalDateTime.now());
        return sensitiveWordRepository.save(word);
    }

    public void deleteSensitiveWord(Long id) {
        sensitiveWordRepository.deleteById(id);
    }

    public Violation createViolation(CreateViolationDto dto) {
        Violation violation = Violation.builder()
                .userId(dto.getUserId()).reason(dto.getReason()).content(dto.getContent())
                .msgId(dto.getMsgId()).action(dto.getAction()).remark(dto.getRemark())
                .createdAt(LocalDateTime.now()).build();
        return violationRepository.save(violation);
    }

    public PageResult<Violation> listViolations(AdminListViolationsDto dto) {
        int page = dto.getPage() != null ? dto.getPage() : 1;
        int pageSize = dto.getPageSize() != null ? dto.getPageSize() : 20;
        Page<Violation> result = violationRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page - 1, pageSize));
        return PageResult.<Violation>builder()
                .items(result.getContent()).total(result.getTotalElements())
                .page(page).pageSize(pageSize).build();
    }

    public Report handleReport(Long adminId, Long reportId, HandleReportDto dto) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Report not found"));
        report.setStatus(dto.getStatus());
        report.setHandledBy(adminId);
        report.setHandleRemark(dto.getRemark());
        report.setHandledAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        return reportRepository.save(report);
    }
}
