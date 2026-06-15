package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.CreateReportDto;
import com.gvchat.im.domain.entity.Report;
import com.gvchat.im.domain.service.ReportService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {
private final ReportService reportService;

    @PostMapping
    public Report create(@CurrentUser SecurityUser user, @Valid @RequestBody CreateReportDto dto) {
        return reportService.create(user.getId(), dto);
    }
}
