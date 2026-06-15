package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.AdminListViolationsDto;
import com.gvchat.im.common.dto.CreateSensitiveWordDto;
import com.gvchat.im.common.dto.CreateViolationDto;
import com.gvchat.im.common.dto.HandleReportDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.common.dto.UpdateSensitiveWordDto;
import com.gvchat.im.domain.entity.Report;
import com.gvchat.im.domain.entity.SensitiveWord;
import com.gvchat.im.domain.entity.Violation;
import com.gvchat.im.domain.service.AdminSecurityService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/security")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminSecurityController {
private final AdminSecurityService adminSecurityService;

    @PostMapping("/sensitive-words")
    public SensitiveWord createSensitiveWord(@Valid @RequestBody CreateSensitiveWordDto dto) {
        return adminSecurityService.createSensitiveWord(dto);
    }

    @PutMapping("/sensitive-words/{id}")
    public SensitiveWord updateSensitiveWord(@PathVariable Long id, @Valid @RequestBody UpdateSensitiveWordDto dto) {
        return adminSecurityService.updateSensitiveWord(id, dto);
    }

    @DeleteMapping("/sensitive-words/{id}")
    public void deleteSensitiveWord(@PathVariable Long id) {
        adminSecurityService.deleteSensitiveWord(id);
    }

    @PostMapping("/violations")
    public Violation createViolation(@Valid @RequestBody CreateViolationDto dto) {
        return adminSecurityService.createViolation(dto);
    }

    @GetMapping("/violations")
    public PageResult<Violation> listViolations(@ModelAttribute AdminListViolationsDto dto) {
        return adminSecurityService.listViolations(dto);
    }

    @PutMapping("/reports/{id}")
    public Report handleReport(@CurrentUser SecurityUser user, @PathVariable Long id, @Valid @RequestBody HandleReportDto dto) {
        return adminSecurityService.handleReport(user.getId(), id, dto);
    }
}
