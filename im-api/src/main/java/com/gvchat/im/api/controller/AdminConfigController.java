package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.BatchUpdateConfigDto;
import com.gvchat.im.common.dto.UpdateConfigDto;
import com.gvchat.im.domain.entity.SystemConfig;
import com.gvchat.im.domain.service.AdminConfigService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/config")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminConfigController {
private final AdminConfigService adminConfigService;

    @GetMapping
    public List<SystemConfig> list() {
        return adminConfigService.listAll();
    }

    @PutMapping
    public SystemConfig upsert(@Valid @RequestBody UpdateConfigDto dto) {
        return adminConfigService.upsert(dto);
    }

    @PostMapping("/batch")
    public Map<String, Object> batchUpdate(@Valid @RequestBody BatchUpdateConfigDto dto) {
        return adminConfigService.batchUpdate(dto);
    }
}
