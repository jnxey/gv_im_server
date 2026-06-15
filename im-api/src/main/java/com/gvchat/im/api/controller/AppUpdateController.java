package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.AppUpdateCheckQueryDto;
import com.gvchat.im.domain.service.AppReleaseService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/config/app-update")
@RequiredArgsConstructor
public class AppUpdateController {
private final AppReleaseService appReleaseService;

    @GetMapping
    public Map<String, Object> checkUpdate(@ModelAttribute AppUpdateCheckQueryDto dto) {
        return appReleaseService.checkUpdate(dto);
    }
}
