package com.gvchat.im.infrastructure.push;

import com.gvchat.im.common.enums.PushProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ApnsPushProvider implements PushSender {
    private static final Logger log = LoggerFactory.getLogger(ApnsPushProvider.class);

    @Override
    public PushProvider provider() {
        return PushProvider.APNS;
    }

    @Override
    public void send(String token, PushNotification notification) {
        log.debug("Push via APNS to token={} title={}", token, notification.getTitle());
        // integrate with APNS SDK in production
    }
}
