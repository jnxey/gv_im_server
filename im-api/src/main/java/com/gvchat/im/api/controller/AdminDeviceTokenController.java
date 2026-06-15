package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.domain.entity.DeviceToken;
import com.gvchat.im.domain.service.DeviceTokenService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/device-tokens")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminDeviceTokenController {
private final DeviceTokenService deviceTokenService;

    @GetMapping("/{userId}")
    public List<DeviceToken> listByUser(@PathVariable Long userId) {
        return deviceTokenService.getTokensForUser(userId);
    }
}
