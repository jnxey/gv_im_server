package com.gvchat.im.infrastructure.push;

import com.gvchat.im.common.enums.PushProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class JpushPushProvider implements PushSender {
    private static final Logger log = LoggerFactory.getLogger(JpushPushProvider.class);

    @Override
    public PushProvider provider() {
        return PushProvider.JPUSH;
    }

    @Override
    public void send(String token, PushNotification notification) {
        log.debug("Push via JPUSH to token={} title={}", token, notification.getTitle());
        // integrate with JPUSH SDK in production
    }
}
