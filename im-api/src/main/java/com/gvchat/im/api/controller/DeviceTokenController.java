package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.RegisterDeviceTokenDto;
import com.gvchat.im.common.dto.RemoveDeviceTokenDto;
import com.gvchat.im.domain.entity.DeviceToken;
import com.gvchat.im.domain.service.DeviceTokenService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/device-tokens")
@RequiredArgsConstructor
public class DeviceTokenController {
private final DeviceTokenService deviceTokenService;

    @PostMapping
    public DeviceToken register(@CurrentUser SecurityUser user, @Valid @RequestBody RegisterDeviceTokenDto dto) {
        return deviceTokenService.registerToken(user.getId(), dto);
    }

    @DeleteMapping
    public Map<String, Boolean> remove(@CurrentUser SecurityUser user, @Valid @RequestBody RemoveDeviceTokenDto dto) {
        deviceTokenService.removeToken(user.getId(), dto);
        return Map.of("ok", true);
    }
}
