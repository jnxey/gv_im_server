package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.domain.service.RtcIceService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rtc")
@RequiredArgsConstructor
public class RtcController {
private final RtcIceService rtcIceService;

    @GetMapping("/ice-servers")
    public List<Map<String, Object>> getIceServers() {
        return rtcIceService.getIceServers();
    }
}
