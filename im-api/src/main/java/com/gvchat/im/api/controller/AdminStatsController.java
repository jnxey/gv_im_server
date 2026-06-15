package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.StatsQueryDto;
import com.gvchat.im.domain.service.AdminStatsService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/stats")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminStatsController {
private final AdminStatsService adminStatsService;

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        return adminStatsService.getOverview();
    }

    @GetMapping("/trend")
    public Map<String, Object> trend(@ModelAttribute StatsQueryDto dto) {
        return adminStatsService.getTrend(dto);
    }
}
