package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.domain.service.AppConfigService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/config/client")
@RequiredArgsConstructor
public class ClientConfigController {
private final AppConfigService appConfigService;

    @GetMapping
    public Map<String, Object> getClientConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("privateChatEnabled", appConfigService.getBool("feature.privateChatEnabled"));
        config.put("groupChatEnabled", appConfigService.getBool("feature.groupChatEnabled"));
        config.put("recallEnabled", appConfigService.getBool("feature.recallEnabled"));
        config.put("pushEnabled", appConfigService.getBool("push.enabled"));
        return config;
    }
}
