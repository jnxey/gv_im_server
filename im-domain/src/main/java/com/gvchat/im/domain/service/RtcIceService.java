package com.gvchat.im.domain.service;

import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.service.AppConfigService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RtcIceService {
    private final AppConfigService appConfigService;

public List<Map<String, Object>> getIceServers() {
        if (!appConfigService.getBool("rtc.enabled")) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "RTC disabled");
        }
        return appConfigService.get("rtc.iceServers");
    }
}
