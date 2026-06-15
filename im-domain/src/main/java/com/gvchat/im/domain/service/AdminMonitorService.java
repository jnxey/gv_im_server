package com.gvchat.im.domain.service;

import com.gvchat.im.domain.service.OnlineService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminMonitorService {
    private final OnlineService onlineService;

public Map<String, Object> getOnlineStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("onlineUsers", onlineService.getOnlineUsers());
        stats.put("onlineCount", onlineService.getOnlineUsers().size());
        return stats;
    }
}
