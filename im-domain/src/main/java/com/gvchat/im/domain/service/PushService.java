package com.gvchat.im.domain.service;

import com.gvchat.im.domain.port.PushDeliveryPort;
import com.gvchat.im.domain.service.AppConfigService;
import com.gvchat.im.domain.service.OnlineService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PushService {
    private final PushDeliveryPort pushDeliveryPort;
    private final OnlineService onlineService;
    private final AppConfigService appConfigService;

public void pushToUser(Long userId, String title, String body, Map<String, String> data) {
        if (!appConfigService.getBool("push.enabled")) return;
        if (onlineService.isOnline(userId)) return;
        pushDeliveryPort.pushToUser(userId, title, body, data != null ? data : Map.of());
    }

    public void pushToUsers(List<Long> userIds, String title, String body, Map<String, String> data) {
        if (!appConfigService.getBool("push.enabled") || userIds.isEmpty()) return;
        List<Long> offline = userIds.stream().filter(id -> !onlineService.isOnline(id)).toList();
        if (offline.isEmpty()) return;
        pushDeliveryPort.pushToUsers(offline, title, body, data != null ? data : Map.of());
    }
}
