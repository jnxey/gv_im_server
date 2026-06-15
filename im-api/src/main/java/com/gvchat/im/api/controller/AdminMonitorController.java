package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.domain.service.AdminMonitorService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/monitor")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminMonitorController {
private final AdminMonitorService adminMonitorService;

    @GetMapping("/online")
    public Map<String, Object> onlineStats() {
        return adminMonitorService.getOnlineStats();
    }
}
